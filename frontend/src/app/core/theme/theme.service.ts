import { DOCUMENT } from '@angular/common';
import { inject, Injectable, signal } from '@angular/core';

export type Theme = 'dark' | 'light';

/**
 * Dark (default) or light theme. Both use the same CSS variables (styles.css); the light values apply
 * when `<html>` has the `light` class. The choice is remembered; without one the OS preference wins.
 * index.html applies the saved theme before Angular starts, so there is no flash on load.
 */
@Injectable({ providedIn: 'root' })
export class ThemeService {
  static readonly STORAGE_KEY = 'nexotracker-theme';

  private readonly document = inject(DOCUMENT);
  private readonly current = signal<Theme>(this.initialTheme());

  readonly theme = this.current.asReadonly();

  constructor() {
    this.apply(this.current());
  }

  toggle(): void {
    const next: Theme = this.current() === 'dark' ? 'light' : 'dark';
    this.current.set(next);
    this.apply(next);
    try {
      localStorage.setItem(ThemeService.STORAGE_KEY, next);
    } catch {
      // Storage disabled (private mode): the theme still changes for this visit.
    }
  }

  private initialTheme(): Theme {
    try {
      const saved = localStorage.getItem(ThemeService.STORAGE_KEY);
      if (saved === 'dark' || saved === 'light') {
        return saved;
      }
    } catch {
      // Storage disabled: fall back to the OS preference.
    }
    const prefersLight = this.document.defaultView?.matchMedia?.('(prefers-color-scheme: light)').matches;
    return prefersLight ? 'light' : 'dark';
  }

  private apply(theme: Theme): void {
    this.document.documentElement.classList.toggle('light', theme === 'light');
  }
}
