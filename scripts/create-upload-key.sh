#!/usr/bin/env bash
set -euo pipefail

key_path="${1:-$HOME/.android/vikis-media-upload-key.jks}"

if [[ -e "$key_path" ]]; then
  echo "Refusing to overwrite existing file: $key_path" >&2
  exit 1
fi

if ! command -v keytool >/dev/null 2>&1; then
  echo "keytool is required; install a JDK and try again." >&2
  exit 1
fi

mkdir -p "$(dirname "$key_path")"
keytool -genkeypair \
  -keystore "$key_path" \
  -storetype JKS \
  -alias upload \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -dname "CN=Viki's Media House"

chmod 600 "$key_path"
printf 'Created persistent upload key: %s\n' "$key_path"
echo "Back it up securely and keep the passwords in a password manager."
