import { provideHttpClient } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { MatchSummary, Participant } from '../../../shared/models/match.models';
import { MatchHistory } from './match-history';

function player(overrides: Partial<Participant> = {}): Participant {
  return {
    puuid: 'p-1',
    riotIdGameName: 'Nexo',
    riotIdTagline: 'LAN',
    teamId: 100,
    championId: 103,
    championName: 'Ahri',
    champLevel: 16,
    teamPosition: 'MIDDLE',
    win: true,
    kills: 7,
    deaths: 2,
    assists: 9,
    creepScore: 192,
    goldEarned: 12_500,
    damageToChampions: 25_000,
    damageTaken: 18_000,
    visionScore: 21,
    items: [3089, 3020, 0, 0, 0, 0, 3340],
    summonerSpells: [4, 14],
    keystone: 8112,
    primaryStyle: 8100,
    subStyle: 8300,
    ...overrides,
  };
}

function match(matchId: string, participant: Participant, remake = false): MatchSummary {
  return {
    matchId,
    queueId: 420,
    gameMode: 'CLASSIC',
    gameCreation: 0,
    gameDuration: 1800,
    remake,
    player: participant,
    players: [],
  };
}

describe('MatchHistory', () => {
  let fixture: ComponentFixture<MatchHistory>;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideRouter([])] });
    fixture = TestBed.createComponent(MatchHistory);
  });

  it('shows an empty message without matches', () => {
    fixture.componentRef.setInput('matches', []);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('No hay partidas recientes.');
  });

  it('renders result, KDA, CS per minute and a link to the match', () => {
    fixture.componentRef.setInput('matches', [
      match('LA1_1', player()),
      match('LA1_2', player({ win: false })),
      match('LA1_3', player(), true),
    ]);
    fixture.detectChanges();

    const rows = fixture.nativeElement.querySelectorAll('a') as NodeListOf<HTMLAnchorElement>;
    expect(rows).toHaveLength(3);
    expect(rows[0].getAttribute('href')).toBe('/match/LA1_1');
    expect(rows[0].textContent).toContain('Victoria');
    expect(rows[0].textContent).toContain('Clasificatoria Solo/Dúo · 30:00');
    expect(rows[0].textContent).toContain('8.00 KDA');
    expect(rows[0].textContent).toContain('6.4');
    expect(rows[1].textContent).toContain('Derrota');
    expect(rows[2].textContent).toContain('Remake');
    // Two items + four empty slots (the trinket is not shown).
    expect(rows[0].querySelectorAll('img[src*="/img/item/"]')).toHaveLength(2);
  });
});
