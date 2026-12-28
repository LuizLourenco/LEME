#!/usr/bin/env bash
# Gera o CSS com a CLI standalone do Tailwind (ADR-004). Uso: scripts/tailwind.sh [--minify|--watch]
set -euo pipefail
cd "$(dirname "$0")/.."
VERSAO=v4.3.5
case "$(uname -s)-$(uname -m)" in
  Linux-x86_64)  ARQ=tailwindcss-linux-x64;   SHA=e47695cee3f0d90623a91f3939b08bdee610eb5ad99340adff9d4145b284d6cc ;;
  Linux-aarch64) ARQ=tailwindcss-linux-arm64; SHA=ffcd0d21dbd7c605dc12743ff0c0b47debc963c86b399674084c1c8f2c96ecad ;;
  Darwin-arm64)  ARQ=tailwindcss-macos-arm64; SHA=f3f4f5d1727e2b693b8f1c9a1492b5dd87008c86ea286bee1589cb458e6235fc ;;
  Darwin-x86_64) ARQ=tailwindcss-macos-x64;   SHA=a63702686a3ed048b3135d84a73be49ea9d47f880c9b20e54b3ef60934ad8cdf ;;
  MINGW*|MSYS*)  ARQ=tailwindcss-windows-x64.exe; SHA=2803583268c53f4713e89943e211081fddb186c0a4a7d07b5c342c6ae853ec95 ;;
  *) echo "Sistema sem binário do Tailwind configurado: $(uname -sm)" >&2; exit 1 ;;
esac
BIN=".tools/$VERSAO/$ARQ"
confere() { echo "$SHA  $1" | { command -v sha256sum >/dev/null && sha256sum -c - || shasum -a 256 -c -; } >/dev/null 2>&1; }
if ! confere "$BIN"; then
  mkdir -p "$(dirname "$BIN")"
  curl -fsSL -o "$BIN.tmp" "https://github.com/tailwindlabs/tailwindcss/releases/download/$VERSAO/$ARQ"
  confere "$BIN.tmp" || { echo "Checksum do Tailwind não confere" >&2; rm -f "$BIN.tmp"; exit 1; }
  mv "$BIN.tmp" "$BIN"
  chmod +x "$BIN"
fi
"$BIN" -i src/main/frontend/app.css -o target/classes/static/css/app.css "$@"
