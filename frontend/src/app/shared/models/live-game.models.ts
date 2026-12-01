/** `GET /summoners/{puuid}/live-game` (204 when the player is not in a game). */
export interface LiveGame {
  gameId: number;
  platformId: string;
  queueId: number;
  gameMode: string;
  mapId: number;
  /** Epoch ms; 0 while the game is loading. */
  gameStartTime: number;
  /** Seconds since the start, at the time of the request. */
  gameLength: number;
  participants: LiveParticipant[];
  bans: LiveBan[];
}

export interface LiveParticipant {
  puuid: string | null;
  gameName: string | null;
  tagLine: string | null;
  teamId: number;
  championId: number;
  spell1Id: number;
  spell2Id: number;
  keystone: number | null;
  primaryStyle: number | null;
  subStyle: number | null;
  bot: boolean;
}

export interface LiveBan {
  teamId: number;
  /** -1 when the turn had no ban. */
  championId: number;
  pickTurn: number;
}
