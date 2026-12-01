/** `GET /champions/rotation/{server}`. */
export interface ChampionRotation {
  server: string;
  freeChampionIds: number[];
  freeChampionIdsForNewPlayers: number[];
  maxNewPlayerLevel: number;
}

/** `GET /champions/{championName}/stats`: computed from the matches stored by NexoTracker. */
export interface ChampionStats {
  queueId: number | null;
  sampleMatches: number;
  pickRate: number;
  overall: ChampionPerformance;
  positions: PositionStats[];
}

/** Also each element of `GET /summoners/{puuid}/champion-stats`. */
export interface ChampionPerformance {
  championId: number;
  championName: string;
  games: number;
  wins: number;
  losses: number;
  winRate: number;
  avgKills: number | null;
  avgDeaths: number | null;
  avgAssists: number | null;
  kda: number | null;
  avgCreepScore: number | null;
  avgDamageToChampions: number | null;
  avgGoldEarned: number | null;
}

export interface PositionStats {
  /** Empty when Riot assigns no position (ARAM...). */
  position: string;
  games: number;
  wins: number;
  winRate: number;
  playRate: number;
}
