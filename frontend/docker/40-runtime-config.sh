#!/bin/sh
# Generates config.js from environment variables before nginx starts, so the same image can be
# promoted across environments without rebuilding. Values are escaped as JSON strings, so an
# environment value cannot inject script code.
set -eu

target="${RUNTIME_CONFIG_FILE:-/usr/share/nginx/html/config.js}"
api_url=$(printf '%s' "${APP_API_URL:-/api}" | sed 's#/*$##')
escaped=$(printf '%s' "$api_url" | sed 's/\\/\\\\/g; s/"/\\"/g; s/</\\u003c/g')

printf 'window.__APP_CONFIG__ = { "apiUrl": "%s" };\n' "$escaped" > "$target"
echo "runtime-config: apiUrl=$api_url"
