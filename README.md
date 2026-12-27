MATIX Files is a fork of Vault X by D.Paradox, licensed under GPL-3.0.

<p align="center"><img src="docs/screenshots/icon.png" width="120" alt="MATIX Files icon"></p>

# MATIX Files

Developed by Mahmoud Nasef — https://github.com/mahmoud-nasef-dev

**Same app but multiple identity.**
**Your Files. Your Cloud. Your Control.**

MATIX Files is an all-in-one Android file manager: six complete UI identities, a full APK manager (clone, sign, downgrade, merge, split install), Telegram cloud backup, self-hosted share links, media tools and viewers — in one app. Kotlin, Jetpack Compose, Material 3.

Package `dev.mahmoud.matixfiles` · minSdk 26 (Android 8.0) · compile/targetSdk 34 · current source version **1.0.0 (versionCode 43)**

MATIX Files is fully open source and fully free forever. No premium tier, no ads, no account needed — everything it can do, it does for everyone.

> **Release status:** v1.0.0 (versionCode 43) is the current source version.

Version history lives in [CHANGELOG.md](CHANGELOG.md).


## Screenshots

<p align="center">
  <img src="docs/screenshots/2-home.png" width="30%" alt="Home">
  <img src="docs/screenshots/1-cloud.png" width="30%" alt="Telegram Cloud">
  <img src="docs/screenshots/3-tools.png" width="30%" alt="Tools">
</p>

## Six UI styles, one app

Most file managers give you dark mode and light mode. MATIX Files gives you six complete identities — switch in Settings (the app restarts into the new style):

1. **MATIX Files** (default) — royal blue, deep navy and cyan brand identity with Lucide icons
2. **Main (Classic)** — the original clean MATIX Files look
3. **Purple Dark** — deep purple-black, bubbly cards, lavender accents
4. **Cyan Pro / Root Files** — dark navy pro-tool feel with cyan accents
5. **Dual-Pane** — two independent file panes side by side, built for copying between folders
6. **Marin** — soft pink anime theme; Marin faces on buttons, cards and toggles (toggle OFF = upset face, ON = happy face)

Every style covers every screen — dashboard, files, dual-pane, library, APK manager, settings, editor, viewers, dialogs and menus — and every style works with **Light / Dark / AMOLED** modes plus optional **Liquid Glass**. The hero cards are designed differently per style, not just recoloured, and the in-app logo follows the theme.

## Files

- Browse internal storage, SD card and USB; list/grid, sort, hidden files, search, multi-select
- Copy / cut / paste (also into several folders at once), rename (only the base name is selected, the extension is kept and still editable), new file/folder, properties
- Favorites, recents, storage rings, quick access, categories, custom shortcuts
- **Dual-Pane**: two independent panes (default internal storage + Download), path headers, counts, active-pane highlight, independent scrolling, `..` parent row, long-press selection with Copy/Move to the other pane; back goes up a pane before it ever exits
- **System file access** (optional Root or Shizuku, Settings): list, open, copy, rename and delete inside `Android/data` and `Android/obb`; root `/` and `/system` browsing in Dual-Pane
- **Recycle bin**: delete → bin, restore, delete forever, auto-clean after 7/15/30 days
- **Storage analyzer**: largest files and folders, big files, duplicates, junk and empty folders
- **File picker for other apps**: other apps' "choose a file" can open MATIX Files's own screens (multi-select, file-type filtering), and MATIX Files can appear as a read-only provider in the system picker

## APK Manager

Installed apps and APK files on storage, with icons, versions and sizes. Everything below is built in:

- **Install / uninstall / extract** — install APKs, uninstall apps, extract / back up an installed app's APK to `Download/VaultX_APKs` (split apps are backed up as one `.apks` bundle; originals and earlier backups are never overwritten)
- **Clone** — clone an APK with a new package name (default `old.clone1`, then `.clone2`) and app name; rewrites the manifest, provider authorities, custom permissions and process names, strips the old signature and re-signs. Split APKs show a clear unsupported error
- **Sign** — sign any APK with **V1, V2, V3 in any combination** using a persistent MATIX Files keystore kept in app-private storage
- **Downgrade** — force-downgrade an installed app to an older APK while keeping its data, through **Shizuku** (or Root) with `pm install -d -r`. Shows installed vs APK version and warns first: the signature must match, data written by the newer version can crash the older one, system apps may refuse, split apps are not supported
- **Split-APK Merge** — merge a split bundle (`.apks` / `.apkm` / `.xapk`) into one standalone APK, signed V1+V2+V3 with the MATIX Files key; other-CPU splits are skipped. A merged APK cannot update the original install, and signature / Play Integrity checks may fail
- **Split Install** — install a split bundle directly through Shizuku (or Root) using an install session (`pm install-create` / `install-write` / `install-commit`, so it also works on ROMs without `pm install-multiple`); the original signature is kept, other-CPU splits are skipped, and Merge is offered as a fallback
- **App details** — permissions (granted/denied), activities / services / receivers / providers, signature SHA-256, install/update dates, min/target SDK, frozen/system/split badges
- **Batch uninstall** — select several apps and uninstall them in one go through Shizuku (or Root), with a confirmation list
- **Freeze / unfreeze** — disable an app without uninstalling it (`pm disable-user` / `pm enable`)
- **Clear data / clear cache** — for other apps, through Shizuku (or Root), with confirmation
- **APK compare** — compare two APK files: version, size, package, SDK, whether the signatures match, and the permissions difference
- **View APK contents** — browse inside an APK like MT Manager: folder tree, file search, sizes, text and image preview, extract files, and `AndroidManifest.xml` decoded into readable XML. Read-only, no extra library.

### MATIX Files Installer — powered by Shizuku

MATIX Files registers itself as an installer for `.apk` / `.apks` / `.apkm` / `.xapk` files opened from other apps. Tap an APK in any file manager and **MATIX Files Installer** appears in the chooser, showing the app icon, name, version (vs the installed one) and size, with Install (Shizuku), system installer, Downgrade (when the APK is older), Merge (for bundles), Clone and View contents.

## Cloud & sharing

- **Telegram cloud** — Bot API **or TDLib** (your own account). Upload + Restore, upload queue with pause/resume/retry, folder structure kept, several channels at once, big files uploaded in parts, scheduled auto-backup with de-dup (optionally only while charging), upload history, optional AES-256-GCM encrypted upload (`.vxenc`)
- **Cloud Media** — every folder with photos, videos or audio; tick whole folders and channels (or Saved Messages), upload once or auto-upload new files
- **Cloud Stream** — videos in your channels (or a pasted t.me link) play in the browser straight from Telegram, no download; share the stream link with other devices on the same Wi-Fi
- **Share links** — per-link server: password or username + password, expiry, folder browser with search, range downloads, wrong-password kill, access logs, pause/resume; LAN URL plus a public tunnel (your own Cloudflare domain, Cloudflare quick tunnel, SSH fallback)
- **Google Drive** — Drive browser with your own OAuth client, no Google Play services needed; multiple accounts, upload/download, trash
- **FTP server** — browse and transfer files from a computer on the same network

Files uploaded in one Telegram mode can only be downloaded in the same mode (file IDs differ). MATIX Files intentionally has upload + Restore only — there is no dedicated Telegram download feature.

## Tools & viewers

- **PDF tools** — images to one PDF, merge PDFs in your chosen order, split a PDF by page range; progress and Cancel, results are new files
- **Media compressor** — photos (quality, longest side, JPEG/WebP) and videos (resolution, bit rate, MP4/H.264); background run with notification and Cancel, before/after sizes, never overwrites the original
- **Archives** — create ZIP / 7Z / TAR.GZ; extract ZIP / 7Z / TAR / TAR.GZ / TGZ / GZ (zip-slip safe); browse and edit inside a zip without extracting. No RAR
- **Cache cleaner** — clear other apps' cache with Root / Shizuku (no accessibility-permission tricks)
- **Encrypted vault** — AES-256-GCM secret vault: import files in, export them back out, portable `.vxenc` encrypted files
- **Viewers** — image (swipe, pinch zoom, rotate), video (Media3: playlist, speed, subtitles, resume, gestures), music with background playback and notification controls, PDF (zoom, rotate, night mode, go to page)
- **Text editor** — syntax highlighting, line numbers, bracket matching, indent guides, find & replace, undo/redo, wrap, font size, go-to-line; also appears in the system "Open with" chooser as **MATIX Files Editor**
- **Library** — images, videos, audio, documents, APK files, compressed and extracted files, new files and favorites in one place

## Safety & housekeeping

- **App lock** — biometric / device PIN lock for the whole app
- **Database backup** — export / import the app database, reset it, or back it up to Telegram (uploaded and pinned) and restore from the pinned backup
- **Updates** — Settings → App updates: GitHub repository link, automatic check, newer releases list
- **Crash report** — after a crash, the next launch shows the stack trace with a Copy button; secrets (tokens, passwords, keys) are redacted from logs
- Haptic feedback, exit confirmation, share/tunnel console with live server logs, built-in Help & guides and Privacy policy

## Permissions, explained

MATIX Files asks only for what its features need, and the powerful ones are optional:

| Permission | Why |
|---|---|
| All files access (`MANAGE_EXTERNAL_STORAGE`) | It is a file manager — browsing and managing files everywhere |
| Install / delete packages | Installing APKs and uninstalling apps from APK Manager |
| Query all packages | Listing installed apps in APK Manager and detecting Shizuku forks |
| Usage access | Per-app cache sizes in the cache cleaner |
| Notifications, foreground service, wake lock, battery-optimization exemption | Uploads, backups, compression, share/FTP/stream servers and music keep running in the background |
| Internet, network/Wi-Fi state | Telegram, Drive, share links, tunnels, update check |
| Biometric | App lock |
| Vibrate | Haptic feedback |

Root and Shizuku are **optional**: without them everything works except system-folder access, downgrade, split install, freeze, batch uninstall, clear data/cache of other apps and the cache cleaner. MATIX Files never asks for accessibility or device-admin permission.

## Build & run

1. Open this folder in **Android Studio Koala (2024.1.1) or newer**.
2. Let Gradle sync. It downloads automatically: Gradle 8.7, the Android SDK pieces Studio asks for, all libraries, **TDLib** from JitPack, and **cloudflared** (ARM64) via the `fetchCloudflared` Gradle task.
3. Press Run. On first launch grant **All files access**.

Command line: `./gradlew assembleDebug` (wrapper included).

Things that still need you:

- **Telegram API ID + API hash** for TDLib mode: free, from https://my.telegram.org → *API development tools*. Type them once in the app (Settings → Telegram → TDLib), then log in with your phone number/code. No API ID is needed in Bot API mode, only a bot token.
- **Google Drive** needs your own OAuth client of type "Desktop app" (steps are shown in the app).

## Signed release build

Put your keystore at the project root as `mykeystore` (or set `VAULTX_KEYSTORE` to its path), then:

```
export KEYSTORE_PASSWORD=<your keystore password>
export KEY_ALIAS=<your key alias>
export KEY_PASSWORD=<your key password>
./gradlew assembleRelease
```

Alternatively keep the same values in a `keystore.properties` file at the project root (never commit it) and read them from `app/build.gradle.kts`. Keep your keystore and its password safe — losing them means you can never update your signed builds again. That is your own responsibility; MATIX Files will never ask for them in chat or anywhere else.


## Credits

MATIX Files is developed by **Mahmoud Nasef** (https://github.com/mahmoud-nasef-dev), based on Vault X by **D.Paradox**. Key open-source libraries: Jetpack Compose / Material 3, Media3, Room, Coil, Ktor, OkHttp, PdfBox-Android, ARSCLib (APK manifest/resources rewrite), AOSP apksig (V1/V2/V3 signing), Bouncy Castle, Apache Commons Compress, Shizuku API, TDLib, cloudflared.

## License

GPL-3.0. MATIX Files is free and open source, forever — no premium version will ever exist.
