/** `GET /summoners/{server}/{gameName}/{tagLine}`, `GET /summoners/{puuid}`, `POST /summoners/{puuid}/refresh`. */
export interface SummonerProfile {
  puuid: string;
  name: string;
  tag: string;
  server: string;
  profileIconId: number;
  revisionDate: number;
  summonerLevel: number;
  /** Last synchronization with Riot (epoch ms). */
  lastUpdatedAt: number;
  ranked: LeagueEntry[];
  /** Highest standing NexoTracker has recorded per queue since the profile was first tracked. */
  peaks: LeaguePeak[];
}

export interface LeaguePeak {
  /** RANKED_SOLO_5x5 or RANKED_FLEX_SR. */
  queueType: string;
  tier: string;
  division: string;
  leaguePoints: number;
  /** When it was recorded (epoch ms). */
  reachedAt: number;
}

export interface LeagueEntry {
  /** RANKED_SOLO_5x5 or RANKED_FLEX_SR. */
  queueType: string;
  tier: string;
  division: string;
  leaguePoints: number;
  wins: number;
  losses: number;
  hotStreak: boolean;
}

/** `GET /summoners/{puuid}/masteries`. */
export interface ChampionMastery {
  championId: number;
  championLevel: number;
  championPoints: number;
  lastPlayTime: number;
}
