import { duration, kda, perMinute, positionName, queueName, thousands, tierName, timeAgo, winRate } from './format';
import { parseRiotId } from './servers';

describe('format', () => {
  it('formats durations, rates and big numbers', () => {
    expect(duration(1805)).toBe('30:05');
    expect(kda(7, 0, 9)).toBe(16);
    expect(winRate(64, 51)).toBe(56);
    expect(winRate(0, 0)).toBe(0);
    expect(perMinute(192, 1800)).toBe(6.4);
    expect(thousands(18_400)).toBe('18.4k');
    expect(thousands(null)).toBe('-');
  });

  it('names queues, positions and tiers in Spanish', () => {
    expect(queueName(420)).toBe('Clasificatoria Solo/Dúo');
    expect(queueName(9999, 'CHERRY')).toBe('CHERRY');
    expect(positionName('UTILITY')).toBe('Soporte');
    expect(positionName('')).toBe('Sin rol');
    expect(tierName('GRANDMASTER')).toBe('Gran Maestro');
  });

  it('describes how long ago something happened', () => {
    const now = Date.parse('2026-11-30T12:00:00Z');
    expect(timeAgo(now - 30_000, now)).toBe('hace un momento');
    expect(timeAgo(now - 15 * 60_000, now)).toBe('hace 15 min');
    expect(timeAgo(now - 3 * 3_600_000, now)).toBe('hace 3 h');
    expect(timeAgo(now - 26 * 3_600_000, now)).toBe('hace 1 día');
  });
});

describe('parseRiotId', () => {
  it('splits name and tag, using the server as default tag', () => {
    expect(parseRiotId(' Hide on bush#KR1 ', 'KR')).toEqual({ gameName: 'Hide on bush', tagLine: 'KR1' });
    expect(parseRiotId('Nexo', 'LAN')).toEqual({ gameName: 'Nexo', tagLine: 'LAN' });
    expect(parseRiotId('Nexo#', 'LAN')).toEqual({ gameName: 'Nexo', tagLine: 'LAN' });
    expect(parseRiotId('  #TAG', 'LAN')).toBeNull();
  });
});
