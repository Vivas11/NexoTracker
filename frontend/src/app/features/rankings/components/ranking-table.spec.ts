import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { RankingEntry, RankingPage } from '../../../shared/models/ranking.models';
import { RankingTable } from './ranking-table';

function entry(puuid: string, position: number | null, gameName: string | null): RankingEntry {
  return {
    position,
    puuid,
    gameName,
    tagLine: gameName ? 'LAN' : null,
    tier: 'CHALLENGER',
    division: 'I',
    leaguePoints: 1500,
    wins: 300,
    losses: 200,
    hotStreak: false,
  };
}

describe('RankingTable', () => {
  let fixture: ComponentFixture<RankingTable>;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideRouter([])] });
    fixture = TestBed.createComponent(RankingTable);
  });

  it('links tracked players and asks to open the others', () => {
    const page: RankingPage = {
      server: 'LAN',
      queue: 'RANKED_SOLO_5x5',
      tier: 'CHALLENGER',
      division: null,
      page: 1,
      totalEntries: 2,
      entries: [entry('p-1', 1, 'Top'), entry('p-2', 2, null)],
    };
    fixture.componentRef.setInput('ranking', page);
    fixture.detectChanges();
    const opened: string[] = [];
    fixture.componentInstance.openPlayer.subscribe((puuid) => opened.push(puuid));

    const link = fixture.nativeElement.querySelector('a') as HTMLAnchorElement;
    expect(link.getAttribute('href')).toBe('/profile/LAN/Top/LAN');
    expect(fixture.nativeElement.textContent).toContain('60%');

    (fixture.nativeElement.querySelector('button') as HTMLButtonElement).click();
    expect(opened).toEqual(['p-2']);
  });
});
