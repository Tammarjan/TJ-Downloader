#!/data/data/com.termux/files/usr/bin/bash
set -e
src="$(cd "$(dirname "$0")" && pwd)"
mkdir -p "$HOME/.tj-kids" "$HOME/bin"
dest="$HOME/bin/termux-url-opener"
if [[ -e "$dest" ]] && ! cmp -s "$dest" "$src/termux-url-opener-tj"; then
  echo "Existing termux-url-opener found; not overwritten. Back it up manually before using this integration."
  exit 1
fi
install -m 700 "$src/download.sh" "$HOME/.tj-kids/download.sh"
install -m 700 "$src/termux-url-opener-tj" "$dest"
if [[ -f "$HOME/.termux/termux.properties" ]]; then
  sed -i '/^[[:space:]]*allow-external-apps[[:space:]]*=/d' "$HOME/.termux/termux.properties"
  printf '\nallow-external-apps = false\n' >> "$HOME/.termux/termux.properties"
  termux-reload-settings
fi
echo "TJ public URL helper installed. Existing packages preserved."
