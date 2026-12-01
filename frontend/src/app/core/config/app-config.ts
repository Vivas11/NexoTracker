import { InjectionToken } from '@angular/core';

/** Settings that may change between environments without rebuilding the application. */
export interface AppConfig {
  /** Base URL of the REST API, e.g. `/api` (same origin, default) or `https://api.example.com/api`. */
  readonly apiUrl: string;
}

export const DEFAULT_APP_CONFIG: AppConfig = { apiUrl: '/api' };

interface RuntimeConfigHolder {
  __APP_CONFIG__?: Partial<AppConfig>;
}

/**
 * Merges the values defined in `public/config.js` (`window.__APP_CONFIG__`) over the defaults.
 * Exported for tests; application code injects {@link APP_CONFIG}.
 */
export function readRuntimeConfig(
  holder: RuntimeConfigHolder = globalThis as RuntimeConfigHolder,
): AppConfig {
  const runtime = holder.__APP_CONFIG__ ?? {};
  const apiUrl = runtime.apiUrl?.trim() || DEFAULT_APP_CONFIG.apiUrl;
  return { apiUrl: apiUrl.replace(/\/+$/, '') };
}

export const APP_CONFIG = new InjectionToken<AppConfig>('APP_CONFIG', {
  providedIn: 'root',
  factory: () => readRuntimeConfig(),
});
