#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
id="${1:-}"; q="${2:-}"
[[ "$q" =~ ^(360|480|720|1080)$ ]] || exit 2
args=(--ignore-config --no-playlist --no-cookies --no-cookies-from-browser)
if [[ "$id" == search ]]; then
  query="${3:-}"
  [[ -n "$query" && "${#query}" -le 180 ]] || exit 2
  echo 'Public search results (check title and channel):'
  python -m yt_dlp --ignore-config --no-cookies --no-cookies-from-browser --flat-playlist --skip-download --print '%(id)s | %(title)s | %(channel)s' -- "ytsearch5:$query" || exit 1
  read -r -p 'Type the matching 11-character video ID, or Enter to cancel: ' id
  [[ -n "$id" ]] || exit 0
fi
[[ "$id" =~ ^[a-zA-Z0-9_-]{11}$ ]] || exit 2
url="https://www.youtube.com/watch?v=$id"
python -m yt_dlp "${args[@]}" --skip-download --print 'Title: %(title)s | Channel: %(channel)s' "$url" || { echo 'Public video unavailable.'; exit 1; }
read -r -p 'Correct video and permission to download? [y/N] ' ok
[[ "$ok" == y || "$ok" == Y ]] || exit 0
out="$HOME/storage/movies/YouTubeKids"; mkdir -p "$out"
python -m yt_dlp "${args[@]}" -f "bv*[height<=$q][ext=mp4]+ba[ext=m4a]/b[height<=$q][ext=mp4]" --merge-output-format mp4 -P "$out" -o '%(title).160B [%(id)s].%(ext)s' "$url"
echo "Saved to Movies/YouTubeKids. Gallery indexing may take a moment."
