# TJ Kids Downloader V1 beta
Experimental parent-operated LSPosed helper for the supplied YouTube Kids APK version. The observed candidate getVideoId() methods may return prefetched rather than active IDs; runtime tests required. Only public videos you have permission to save. No parental-control or protected-content bypass, cookies or tokens.

## Install
Download APK from successful Actions run on kids-downloader-v1. Install, enable in LSPosed/Vector, scope only to YouTube Kids, and force-stop/reopen Kids.
Clone or download this branch and run setup-termux.sh in Termux with Bash. Grant storage and RUN_COMMAND permission only to trusted apps. Device PIN required.
Play a video in Kids, hold Volume Up approximately one second, confirm PIN, select candidate and quality, review actual public video title in Termux and confirm only if correct. If Termux does not open, tap its notification. If no candidates, inspect LSPosed logs for TJ Kids. Disable module if instability occurs.
To undo, disable module, revoke its RUN_COMMAND permission, change allow-external-apps=false in ~/.termux/termux.properties, run termux-reload-settings and remove ~/.tj-kids.

## V2 beta
If the shortcut cannot find an ID, it now opens the authenticated title search helper. Enter the title and channel from the video; select the matching public ID in Termux and confirm permission. This is a fallback, not verified automatic playback detection. Hook diagnostics log callback counts and result types only. Update an existing backend with `cd ~/tj-kids && git pull --ff-only && install -m 700 download.sh ~/.tj-kids/download.sh`. A new APK might need uninstall/reinstall if the debug signing key differs; enable scope again if necessary.

## V3 Google Play compatibility beta
Use `bash setup-play.sh` after pulling the branch. This installs a restricted public URL opener without granting RUN_COMMAND, and refuses to overwrite a different opener. It disables external RUN_COMMAND access. The helper uses Android's standard share intent to the installed Termux app. Confirm the public video in the terminal. No automatic ID detection fix is claimed; enter the exact title and channel if needed. Runtime verification required. If upgrading a differently signed debug APK fails, uninstall only TJ Kids Downloader and re-enable scope after installing the new APK, not Termux.

## V4 beta
Tries a currently playing active Android media-session title, then a single visible title in a video/player/watch title view. Ambiguous results are not filled. It does not read private tokens or bypass parental controls. Confirm the suggested title and permission as before. If no title is found, show the player title on screen and retry; manual input remains available. Public search results now use numeric selection. Update existing backend using `cd ~/tj-kids && git pull --ff-only && install -m 700 download.sh ~/.tj-kids/download.sh`. Device testing required.
