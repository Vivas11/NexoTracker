import { ChangeDetectionStrategy, Component, computed, effect, inject, input, signal, untracked } from '@angular/core';
import { Router } from '@angular/router';
import { LOADING, LoadState, loadInto } from '../../shared/data/load-state';
import { profileRoute } from '../../shared/lol/servers';
import { ChampionPerformance } from '../../shared/models/champion.models';
import { LiveGame } from '../../shared/models/live-game.models';
import { MatchSummary } from '../../shared/models/match.models';
import { ChampionMastery, SummonerProfile } from '../../shared/models/summoner.models';
import { Button } from '../../shared/ui/button';
import { Spinner } from '../../shared/ui/spinner';
import { StatePanel } from '../../shared/ui/state-panel';
import { ChampionPerformanceTable } from './components/champion-performance-table';
import { LiveGameCard } from './components/live-game-card';
import { MasteryGrid } from './components/mastery-grid';
import { MatchHistory } from './components/match-history';
import { ProfileHeader } from './components/profile-header';
import { RankedCards } from './components/ranked-cards';
import { SummonerService } from './data/summoner.service';

const MATCH_PAGE_SIZE = 10;
const TOP_MASTERIES = 6;
const TOP_CHAMPIONS = 5;

/**
 * Profile of a Riot ID. The profile loads first; masteries, match history, champion statistics and the
 * live game then load in parallel, each with its own state, so a slow section never blocks the page.
 */
@Component({
  selector: 'app-summoner-page',
  imports: [
    Button,
    ChampionPerformanceTable,
    LiveGameCard,
    MasteryGrid,
    MatchHistory,
    ProfileHeader,
    RankedCards,
    Spinner,
    StatePanel,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './summoner-page.html',
})
export class SummonerPage {
  /** Route params (`/profile/:server/:gameName/:tag`). */
  readonly server = input.required<string>();
  readonly gameName = input.required<string>();
  readonly tag = input.required<string>();

  private readonly router = inject(Router);
  private readonly service = inject(SummonerService);

  protected readonly reload = signal(0);
  protected readonly profile = signal<LoadState<SummonerProfile>>(LOADING);
  protected readonly refreshing = signal(false);

  protected readonly masteries = signal<LoadState<ChampionMastery[]>>(LOADING);
  protected readonly championStats = signal<LoadState<ChampionPerformance[]>>(LOADING);
  protected readonly liveGame = signal<LoadState<LiveGame | null>>(LOADING);

  protected readonly matches = signal<MatchSummary[]>([]);
  protected readonly matchesStatus = signal<'loading' | 'ready' | 'error'>('loading');
  protected readonly hasMoreMatches = signal(false);

  /** Changes when another player is shown or the profile is refreshed: reloads the sections. */
  private readonly detailsVersion = signal(0);
  private readonly puuid = computed(() => {
    const state = this.profile();
    return state.status === 'ready' ? state.value.puuid : null;
  });

  constructor() {
    effect((onCleanup) => {
      const [server, gameName, tag] = [this.server(), this.gameName(), this.tag()];
      this.reload();
      // Navigation to the canonical URL of the profile already shown: nothing to load.
      const current = untracked(this.profile);
      if (
        current.status === 'ready' &&
        current.value.server === server &&
        current.value.name === gameName &&
        current.value.tag === tag
      ) {
        return;
      }
      const subscription = loadInto(this.profile, this.service.getProfile(server, gameName, tag));
      onCleanup(() => subscription.unsubscribe());
    });

    // Riot IDs are case-insensitive and stored profiles may live on another server: show the canonical URL.
    effect(() => {
      const state = this.profile();
      if (state.status !== 'ready') {
        return;
      }
      const { server, name, tag } = state.value;
      if (server !== this.server() || name !== this.gameName() || tag !== this.tag()) {
        void this.router.navigate(profileRoute(server, name, tag), { replaceUrl: true });
      }
    });

    effect((onCleanup) => {
      const puuid = this.puuid();
      this.detailsVersion();
      if (!puuid) {
        return;
      }
      const subscriptions = untracked(() => [
        loadInto(this.masteries, this.service.getMasteries(puuid, TOP_MASTERIES)),
        loadInto(this.championStats, this.service.getChampionStats(puuid)),
        loadInto(this.liveGame, this.service.getLiveGame(puuid)),
        this.loadMatches(puuid, true),
      ]);
      onCleanup(() => subscriptions.forEach((subscription) => subscription.unsubscribe()));
    });
  }

  protected refresh(): void {
    const puuid = this.puuid();
    if (!puuid || this.refreshing()) {
      return;
    }
    this.refreshing.set(true);
    this.service.refresh(puuid).subscribe({
      next: (profile) => {
        this.profile.set({ status: 'ready', value: profile });
        this.detailsVersion.update((version) => version + 1);
        this.refreshing.set(false);
      },
      error: () => this.refreshing.set(false),
    });
  }

  protected loadMoreMatches(): void {
    const puuid = this.puuid();
    if (puuid) {
      this.loadMatches(puuid, false);
    }
  }

  protected topChampions(stats: ChampionPerformance[]): ChampionPerformance[] {
    return stats.slice(0, TOP_CHAMPIONS);
  }

  private loadMatches(puuid: string, reset: boolean) {
    const start = reset ? 0 : this.matches().length;
    if (reset) {
      this.matches.set([]);
    }
    this.matchesStatus.set('loading');
    return this.service.getMatches(puuid, start, MATCH_PAGE_SIZE).subscribe({
      next: (page) => {
        this.matches.update((matches) => [...matches, ...page]);
        this.hasMoreMatches.set(page.length === MATCH_PAGE_SIZE);
        this.matchesStatus.set('ready');
      },
      error: () => this.matchesStatus.set('error'),
    });
  }
}
