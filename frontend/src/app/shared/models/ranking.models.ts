/** `GET /rankings/{server}/{queue}`. */
export interface RankingPage {
  server: string;
  queue: string;
  tier: string;
  /** `null` for apex tiers. */
  division: string | null;
  page: number;
  /** Players in the whole apex ladder; `null` below MASTER. */
  totalEntries: number | null;
  entries: RankingEntry[];
}

export interface RankingEntry {
  /** Ladder position; only for apex tiers. */
  position: number | null;
  puuid: string;
  /** Riot ID; `null` when the backend could not resolve it (open the profile by PUUID). */
  gameName: string | null;
  tagLine: string | null;
  tier: string;
  division: string;
  leaguePoints: number;
  wins: number;
  losses: number;
  hotStreak: boolean;
}
