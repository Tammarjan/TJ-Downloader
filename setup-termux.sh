#!/data/data/com.termux/files/usr/bin/bash
set -e
pkg install -y python ffmpeg
python -m pip install -U 'yt-dlp[default]'
termux-setup-storage
mkdir -p "$HOME/.tj-kids" "$HOME/.termux"
cp "$(dirname "$0")/download.sh" "$HOME/.tj-kids/download.sh"
chmod 700 "$HOME/.tj-kids/download.sh"
read -r -p 'Allow trusted apps with RUN_COMMAND permission to run Termux commands? [y/N] ' ok
if [[ "$ok" != y && "$ok" != Y ]]; then exit 1; fi
f="$HOME/.termux/termux.properties"; touch "$f"
sed -i '/^[[:space:]]*allow-external-apps[[:space:]]*=/d' "$f"
printf '\nallow-external-apps = true\n' >> "$f"
termux-reload-settings
printf '\nSetup done. Grant RUN_COMMAND only to the helper.\n'
