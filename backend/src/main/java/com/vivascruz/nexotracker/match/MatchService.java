package com.vivascruz.nexotracker.match;

import com.vivascruz.nexotracker.common.exception.BadRequestException;
import com.vivascruz.nexotracker.common.exception.ResourceNotFoundException;
import com.vivascruz.nexotracker.match.dto.MatchDetailResponse;
import com.vivascruz.nexotracker.match.dto.MatchSummaryResponse;
import com.vivascruz.nexotracker.riot.RiotApiClient;
import com.vivascruz.nexotracker.riot.RiotServer;
import com.vivascruz.nexotracker.summoner.SummonerService;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Match use cases.
 *
 * <p>Matches are immutable, so each one is downloaded from match-v5 only once and then served from the
 * database. A history page costs one Riot call for the ids plus one per match not stored yet.
 *
 * <p>No method-level transaction on purpose: Riot calls happen outside any transaction, and stored
 * matches are read in a short read-only one.
 */
@Service
public class MatchService {

    /** Platform prefix + numeric game id, e.g. {@code LA1_1584213563}. */
    static final Pattern MATCH_ID = Pattern.compile("^([A-Z0-9]{2,5})_(\\d{1,20})$");

    private static final Logger log = LoggerFactory.getLogger(MatchService.class);

    private final MatchRepository repository;
    private final RiotApiClient riotApiClient;
    private final SummonerService summonerService;
    private final MatchMapper mapper;
    private final TransactionTemplate readOnlyTransaction;

    public MatchService(
            MatchRepository repository,
            RiotApiClient riotApiClient,
            SummonerService summonerService,
            MatchMapper mapper,
            PlatformTransactionManager transactionManager) {
        this.repository = repository;
        this.riotApiClient = riotApiClient;
        this.summonerService = summonerService;
        this.mapper = mapper;
        this.readOnlyTransaction = new TransactionTemplate(transactionManager);
        this.readOnlyTransaction.setReadOnly(true);
    }

    /**
     * Recent matches of a tracked summoner, newest first.
     *
     * @param queue optional queue id filter, {@code null} for every queue
     */
    public List<MatchSummaryResponse> getHistory(String puuid, int start, int count, Integer queue) {
        RiotServer server = summonerService.getServerOf(puuid);
        List<String> matchIds = riotApiClient.findMatchIds(puuid, server, start, count, queue);
        if (matchIds.isEmpty()) {
            return List.of();
        }
        importMissing(matchIds, server);

        return readOnlyTransaction.execute(status -> {
            Map<String, Match> stored = repository.findAllById(matchIds).stream()
                    .collect(Collectors.toMap(Match::getMatchId, Function.identity()));
            return matchIds.stream()
                    .map(stored::get)
                    .filter(Objects::nonNull)
                    .map(match -> mapper.toSummary(match, puuid))
                    .toList();
        });
    }

    /** Full match, downloaded from Riot the first time it is requested. */
    public MatchDetailResponse getMatch(String matchId) {
        String normalized = matchId.trim().toUpperCase(Locale.ROOT);
        Matcher matcher = MATCH_ID.matcher(normalized);
        if (!matcher.matches()) {
            throw new BadRequestException("Invalid match id '%s'. Expected e.g. LA1_1584213563.".formatted(matchId));
        }
        if (!repository.existsById(normalized)) {
            store(normalized, RiotServer.fromPlatform(matcher.group(1)));
        }
        return readOnlyTransaction.execute(status -> repository
                .findById(normalized)
                .map(mapper::toDetail)
                .orElseThrow(() -> new ResourceNotFoundException("Match %s was not found".formatted(normalized))));
    }

    private void importMissing(List<String> matchIds, RiotServer server) {
        Set<String> stored = new HashSet<>(repository.findStoredIds(matchIds));
        matchIds.stream().filter(id -> !stored.contains(id)).forEach(id -> store(id, server));
    }

    private void store(String matchId, RiotServer server) {
        Match match = mapper.fromRiot(riotApiClient.findMatch(matchId, server));
        try {
            repository.save(match);
        } catch (DataIntegrityViolationException ex) {
            // Another request imported the same match concurrently: the stored copy is identical.
            log.debug("Match {} was imported concurrently", matchId);
        }
    }
}
