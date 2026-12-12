# TJ Kids Downloader V1 beta
Experimental parent-operated LSPosed helper for the supplied YouTube Kids APK version. The observed candidate getVideoId() methods may return prefetched rather than active IDs; runtime tests required. Only public videos you have permission to save. No parental-control or protected-content bypass, cookies or tokens.

## Install
Download APK from successful Actions run on kids-downloader-v1. Install, enable in LSPosed/Vector, scope only to YouTube Kids, and force-stop/reopen Kids.
Clone or download this branch and run setup-termux.sh in Termux with Bash. Grant storage and RUN_COMMAND permission only to trusted apps. Device PIN required.
Play a video in Kids, hold Volume Up approximately one second, confirm PIN, select candidate and quality, review actual public video title in Termux and confirm only if correct. If Termux does not open, tap its notification. If no candidates, inspect LSPosed logs for TJ Kids. Disable module if instability occurs.
To undo, disable module, revoke its RUN_COMMAND permission, change allow-external-apps=false in ~/.termux/termux.properties, run termux-reload-settings and remove ~/.tj-kids.
