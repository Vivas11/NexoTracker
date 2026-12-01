// Runtime configuration, loaded by index.html before Angular starts.
// In the Docker image this file is regenerated at container startup from environment variables
// (see docker/40-runtime-config.sh), so one image works in every environment without rebuilding.
window.__APP_CONFIG__ = {
  apiUrl: '/api',
};
