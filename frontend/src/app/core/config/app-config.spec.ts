import { DEFAULT_APP_CONFIG, readRuntimeConfig } from './app-config';

describe('readRuntimeConfig', () => {
  it('uses the defaults when config.js defines nothing', () => {
    expect(readRuntimeConfig({})).toEqual(DEFAULT_APP_CONFIG);
  });

  it('reads the API URL and removes trailing slashes', () => {
    expect(readRuntimeConfig({ __APP_CONFIG__: { apiUrl: 'https://api.example.com/api//' } })).toEqual({
      apiUrl: 'https://api.example.com/api',
    });
  });

  it('ignores a blank API URL', () => {
    expect(readRuntimeConfig({ __APP_CONFIG__: { apiUrl: '  ' } })).toEqual(DEFAULT_APP_CONFIG);
  });
});
