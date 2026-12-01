/** Server codes accepted by the backend, most relevant for the audience first. */
export const SERVERS = [
  'LAN',
  'LAS',
  'NA',
  'BR',
  'EUW',
  'EUN',
  'KR',
  'JP',
  'OC',
  'TR',
  'RU',
  'ME',
  'SG',
  'TW',
  'VN',
] as const;

export type ServerCode = (typeof SERVERS)[number];

export const DEFAULT_SERVER: ServerCode = 'LAN';

/** Riot ID typed by a user: `Name#TAG`. */
export interface RiotId {
  readonly gameName: string;
  readonly tagLine: string;
}

/**
 * Parses `Name#TAG`. Without a tag, the server code is used (the default tag of many players, e.g.
 * `Name#LAN`). Returns `null` for empty input.
 */
export function parseRiotId(value: string, server: string): RiotId | null {
  const separator = value.lastIndexOf('#');
  const gameName = (separator < 0 ? value : value.slice(0, separator)).trim();
  const tagLine = (separator < 0 ? '' : value.slice(separator + 1)).trim() || server;
  return gameName ? { gameName, tagLine } : null;
}

/** Route of a profile page. */
export function profileRoute(server: string, gameName: string, tagLine: string): string[] {
  return ['/profile', server, gameName, tagLine];
}
