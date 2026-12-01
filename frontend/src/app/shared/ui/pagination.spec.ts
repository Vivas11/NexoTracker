import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Pagination } from './pagination';

describe('Pagination', () => {
  let fixture: ComponentFixture<Pagination>;

  function labels(): string[] {
    return Array.from(fixture.nativeElement.querySelectorAll('button') as NodeListOf<HTMLButtonElement>).map(
      (button) => button.textContent!.trim(),
    );
  }

  function nextButton(): HTMLButtonElement {
    const buttons = fixture.nativeElement.querySelectorAll('button') as NodeListOf<HTMLButtonElement>;
    return buttons[buttons.length - 1];
  }

  beforeEach(() => {
    fixture = TestBed.createComponent(Pagination);
  });

  it('shows five pages around the current one when the total is known', () => {
    fixture.componentRef.setInput('page', 6);
    fixture.componentRef.setInput('totalPages', 10);
    fixture.detectChanges();

    expect(labels()).toEqual(['Anterior', '4', '5', '6', '7', '8', 'Siguiente']);
    expect(nextButton().disabled).toBe(false);
  });

  it('only offers the next page when the total is unknown and there may be more', () => {
    fixture.componentRef.setInput('page', 2);
    fixture.componentRef.setInput('hasNext', false);
    fixture.detectChanges();

    expect(labels()).toEqual(['Anterior', '1', '2', 'Siguiente']);
    expect(nextButton().disabled).toBe(true);
  });

  it('emits the selected page', () => {
    fixture.componentRef.setInput('page', 1);
    fixture.componentRef.setInput('totalPages', 3);
    fixture.detectChanges();
    const selected: number[] = [];
    fixture.componentInstance.pageChange.subscribe((page) => selected.push(page));

    nextButton().click();

    expect(selected).toEqual([2]);
  });
});
