/** Performance of one player in a match. Ids are resolved with Data Dragon. */
export interface Participant {
  puuid: string;
  riotIdGameName: string | null;
  riotIdTagline: string | null;
  /** 100 blue, 200 red. */
  teamId: number;
  championId: number;
  /** Data Dragon id, e.g. `MonkeyKing`. */
  championName: string;
  champLevel: number;
  /** TOP, JUNGLE, MIDDLE, BOTTOM, UTILITY or empty. */
  teamPosition: string | null;
  win: boolean;
  kills: number;
  deaths: number;
  assists: number;
  creepScore: number;
  goldEarned: number;
  damageToChampions: number;
  damageTaken: number;
  visionScore: number;
  /** Slots 0-6 (0 = empty); slot 6 is the trinket. */
  items: number[];
  summonerSpells: number[];
  keystone: number | null;
  primaryStyle: number | null;
  subStyle: number | null;
}

/** A row of `GET /summoners/{puuid}/matches`. */
export interface MatchSummary {
  matchId: string;
  queueId: number;
  gameMode: string;
  gameCreation: number;
  /** Seconds. */
  gameDuration: number;
  remake: boolean;
  player: Participant;
  players: MatchPlayer[];
}

export interface MatchPlayer {
  puuid: string;
  riotIdGameName: string | null;
  riotIdTagline: string | null;
  teamId: number;
  championId: number;
  championName: string;
}

/** `GET /matches/{matchId}`. */
export interface MatchDetail {
  matchId: string;
  platformId: string;
  queueId: number;
  gameMode: string;
  gameVersion: string;
  gameCreation: number;
  gameDuration: number;
  mapId: number;
  remake: boolean;
  /** Blue team (100) first. */
  teams: MatchTeam[];
}

export interface MatchTeam {
  teamId: number;
  win: boolean;
  championKills: number;
  baronKills: number;
  dragonKills: number;
  towerKills: number;
  inhibitorKills: number;
  participants: Participant[];
}
