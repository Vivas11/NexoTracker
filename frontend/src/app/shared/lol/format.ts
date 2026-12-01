/** Display helpers for League of Legends data. Pure functions: easy to test and to use in pipes. */

const QUEUES: Record<number, string> = {
  400: 'Normal (Selección)',
  420: 'Clasificatoria Solo/Dúo',
  430: 'Normal (Ciega)',
  440: 'Clasificatoria Flexible',
  450: 'ARAM',
  480: 'Partida rápida',
  490: 'Partida rápida',
  700: 'Clash',
  900: 'URF',
  1700: 'Arena',
  1900: 'URF',
};

/** Queue name by queue id; falls back to the game mode. */
export function queueName(queueId: number | null | undefined, gameMode?: string | null): string {
  return (queueId != null ? QUEUES[queueId] : undefined) ?? gameMode ?? 'Partida personalizada';
}

/** Ranked queue type (RANKED_SOLO_5x5 / RANKED_FLEX_SR) for labels. */
export function rankedQueueLabel(queueType: string): string {
  return queueType.includes('SOLO') ? 'SOLO / DÚO' : 'FLEX';
}

/** Seconds → `m:ss`. */
export function duration(seconds: number): string {
  const safe = Math.max(0, Math.floor(seconds));
  return `${Math.floor(safe / 60)}:${String(safe % 60).padStart(2, '0')}`;
}

/** (kills + assists) / deaths, deaths counted as at least one. */
export function kda(kills: number, deaths: number, assists: number): number {
  return (kills + assists) / Math.max(deaths, 1);
}

/** Wins over games as a whole percentage. */
export function winRate(wins: number, losses: number): number {
  const games = wins + losses;
  return games === 0 ? 0 : Math.round((wins / games) * 100);
}

/** Per-minute value, one decimal. */
export function perMinute(value: number, seconds: number): number {
  return seconds > 0 ? Math.round((value / (seconds / 60)) * 10) / 10 : 0;
}

/** 18400 → `18.4k`. */
export function thousands(value: number | null | undefined): string {
  return value == null ? '-' : `${(value / 1000).toFixed(1)}k`;
}

/** `hace 15 min`, `hace 3 h`, `hace 2 días`. */
export function timeAgo(epochMs: number, now: number = Date.now()): string {
  const minutes = Math.max(0, Math.floor((now - epochMs) / 60_000));
  if (minutes < 1) {
    return 'hace un momento';
  }
  if (minutes < 60) {
    return `hace ${minutes} min`;
  }
  const hours = Math.floor(minutes / 60);
  if (hours < 24) {
    return `hace ${hours} h`;
  }
  const days = Math.floor(hours / 24);
  return `hace ${days} ${days === 1 ? 'día' : 'días'}`;
}

const POSITIONS: Record<string, string> = {
  TOP: 'Superior',
  JUNGLE: 'Jungla',
  MIDDLE: 'Central',
  BOTTOM: 'Inferior',
  UTILITY: 'Soporte',
};

/** Riot position → Spanish label; empty positions (ARAM...) become `Sin rol`. */
export function positionName(position: string | null | undefined): string {
  return (position && POSITIONS[position]) || 'Sin rol';
}

const TIERS: Record<string, string> = {
  IRON: 'Hierro',
  BRONZE: 'Bronce',
  SILVER: 'Plata',
  GOLD: 'Oro',
  PLATINUM: 'Platino',
  EMERALD: 'Esmeralda',
  DIAMOND: 'Diamante',
  MASTER: 'Maestro',
  GRANDMASTER: 'Gran Maestro',
  CHALLENGER: 'Retador',
};

export const TIER_CODES = Object.keys(TIERS);
export const APEX_TIERS = ['MASTER', 'GRANDMASTER', 'CHALLENGER'];

/** Riot tier → Spanish label. */
export function tierName(tier: string | null | undefined): string {
  return (tier && TIERS[tier]) || (tier ?? '');
}
