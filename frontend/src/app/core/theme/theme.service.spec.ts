import { TestBed } from '@angular/core/testing';
import { ThemeService } from './theme.service';

describe('ThemeService', () => {
  beforeEach(() => {
    localStorage.clear();
    document.documentElement.classList.remove('light');
  });

  it('restores the saved theme', () => {
    localStorage.setItem(ThemeService.STORAGE_KEY, 'light');

    const service = TestBed.inject(ThemeService);

    expect(service.theme()).toBe('light');
    expect(document.documentElement.classList.contains('light')).toBe(true);
  });

  it('defaults to the light theme when nothing is saved', () => {
    const service = TestBed.inject(ThemeService);

    expect(service.theme()).toBe('light');
    expect(document.documentElement.classList.contains('light')).toBe(true);
  });

  it('restores a saved dark theme', () => {
    localStorage.setItem(ThemeService.STORAGE_KEY, 'dark');

    const service = TestBed.inject(ThemeService);

    expect(service.theme()).toBe('dark');
    expect(document.documentElement.classList.contains('light')).toBe(false);
  });

  it('toggles and remembers the theme', () => {
    localStorage.setItem(ThemeService.STORAGE_KEY, 'dark');
    const service = TestBed.inject(ThemeService);

    service.toggle();

    expect(service.theme()).toBe('light');
    expect(document.documentElement.classList.contains('light')).toBe(true);
    expect(localStorage.getItem(ThemeService.STORAGE_KEY)).toBe('light');

    service.toggle();

    expect(document.documentElement.classList.contains('light')).toBe(false);
  });
});
