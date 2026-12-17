# SpotTube — Spotify + YT Music Hybrid Player

[![Deploy with Vercel](https://vercel.com/button)](https://vercel.com/new/clone?repository-url=https%3A%2F%2Fgithub.com%2Ffp101fs%2Fspotify-ytm-hybrid-player&project-name=spotify-ytm-hybrid-player&repository-name=spotify-ytm-hybrid-player)

A static-first music player that mixes Spotify's 3-pane layout, Daily Mixes and crossfade with YouTube Music's one-click "Start Mix" radio, mood tuning chips and live Up Next queue. It ships with **0 bundled songs**—import your own local music folders/files or search and play via YouTube Music. Your taste profile, playlists and imported audio stay in the browser (localStorage + IndexedDB), and one small server function (`/api/yt`) handles YouTube playback, search and radio.

> The repository is private, so the Deploy button works for accounts that can read it. Vercel will ask you to connect GitHub and will create a copy of the repo in your account.

<p align="center">
  <video src="docs/spot.mp4" controls muted loop width="720"></video>
</p>

[Watch the demo (MP4)](docs/spot.mp4)

https://github.com/user-attachments/assets/5d6b5715-bded-4702-95fe-a259cfd60407

<p align="center">
  <img src="docs/screenshot.png" alt="SpotTube Android app: Home with Supermix and the playing track" width="300">
</p>

## This project has 3 flavors (so far)

All 3 flavors share the same Spotify + YouTube Music hybrid UI. Pick whichever fits your device:

| Flavor | Best for | Where `/api/yt` audio runs | Requirements |
| --- | --- | --- | --- |
| **1. Vercel-hosted web app** | Fastest desktop setup (no local Node server) | Your computer via the bundled `yt-dlp` Chrome/Brave extension (`v1.4.0`) | Chromium browser (Chrome, Brave, Edge, Chromium) + Python 3 on macOS or Linux |
| **2. Local web server** | Full local control, auto-downloads to disk, one-click Settings updates | Local Node dev server (`http://127.0.0.1:5500`) | Node `>= 22.22.2` (+ optional `ffmpeg`) |
| **3. Android app** | Phone playback (no desktop server needed) | On-device `nodejs-mobile` (`127.0.0.1:8787`) | Android device (`arm64-v8a` / `x86_64`); JDK 21 + Android SDK 36 to build from source |

---

### Flavor 1: Vercel-hosted web app (`v1.2.0`) + browser extension (`v1.4.0`)

Because YouTube blocks Vercel's datacenter IPs, the hosted site pairs with the bundled `yt-dlp` Chrome/Brave extension so audio streams straight from YouTube on your own connection.

**Install steps (macOS & Linux):**
1. Open **[slopifi.vercel.app](https://slopifi.vercel.app/)** (or deploy your own copy with the Vercel button above).
2. Click **Install Extension** in the left menu — this downloads `yt-dlp-chrome-extension.zip` and opens a step-by-step modal.
3. Unzip `yt-dlp-chrome-extension.zip`, open `chrome://extensions` (or `brave://extensions`), enable **Developer mode**, click **Load unpacked**, and select the unzipped `yt-dlp-chrome-extension` folder.
4. In the extension's setup tab, click **Copy setup command**, paste it into Terminal, and press Enter (installs the native helper, `yt-dlp`, and `ffmpeg`).
5. *(Flatpak Linux browsers only, e.g. Flatpak Brave)* Quit and reopen the browser once so Flatpak applies the sandbox override.
6. Reload `https://slopifi.vercel.app/` — the left menu button shows **Extension Installed** with a green checkmark.

**Prompt to give an AI agent to install Flavor 1:**
```text
Set up this machine to play YouTube Music on https://slopifi.vercel.app/ using the bundled yt-dlp Chrome/Brave extension:
1. Download https://slopifi.vercel.app/yt-dlp-chrome-extension.zip and unzip it into a permanent folder (e.g. ~/Documents/yt-dlp-chrome-extension).
2. Ensure Python 3, the latest yt-dlp, and ffmpeg are installed (Homebrew on macOS; ~/.local/bin/yt-dlp + apt/dnf/pacman ffmpeg on Linux).
3. Install and register the native messaging helper by running yt_dlp_host.py --register ccdkjpeohhnlgnepjgkoppogpnjpikfa (including Flatpak overrides if Chrome/Brave is a Flatpak).
4. Tell me to load the unzipped folder as an unpacked extension in chrome://extensions (or brave://extensions), restart the browser if it's a Flatpak, and reload https://slopifi.vercel.app/ to verify playback.
```

---

### Flavor 2: Local-installed web server (`v1.2.0`)

Runs the web app and `/api/yt` directly on your machine at `http://127.0.0.1:5500`, with automatic background downloads to `downloads/` and one-click updates in **Settings → Updates**.

**Install steps (macOS, Linux, or WSL):**
1. Make sure **Node.js `>= 22.22.2`** is installed (`node -v`).
2. Clone the repo and install dependencies:
   ```bash
   git clone https://github.com/fp101fs/spotify-ytm-hybrid-player.git
   cd spotify-ytm-hybrid-player
   npm install
   npm run build
   npm start
   ```
3. Open **http://127.0.0.1:5500** in your browser.
4. *(Optional)* Install `ffmpeg` so auto-downloaded `.m4a` tracks are tagged with artist/title metadata.

**Prompt to give an AI agent to install Flavor 2:**
```text
Install and run the local web server flavor of https://github.com/fp101fs/spotify-ytm-hybrid-player:
1. Verify Node.js >= 22.22.2 is installed (upgrade or report if not).
2. Clone https://github.com/fp101fs/spotify-ytm-hybrid-player.git (or pull latest if already cloned), run `npm install`, `npm run build`, and `npm test` to verify everything passes.
3. Start the dev server with `npm start` (serves http://127.0.0.1:5500 with /api/yt) and verify GET http://127.0.0.1:5500/api/yt/status returns {"ok":true,...}.
4. Open http://127.0.0.1:5500 in my browser.
```

---

### Flavor 3: Android app (`v1.1.2` debug APK)

Wraps the same frontend and an on-device Node backend (`nodejs-mobile` on `127.0.0.1:8787`) in a Capacitor Android APK.

**Install steps (prebuilt APK):**
1. Download `spotify-ytm-v1.1.2-debug.apk` from the [v1.1.2 GitHub release](https://github.com/fp101fs/spotify-ytm-hybrid-player/releases/tag/v1.1.2) on your Android phone (`arm64-v8a` or `x86_64`).
2. Open the downloaded `.apk` and allow installing from your browser/files app if prompted.

**Build from source** (needs JDK 21 + Android SDK platform/build-tools 36): see [Android app (v1.1.2)](#android-app-v112) below.

**Prompt to give an AI agent to install Flavor 3:**
```text
Build and install the Android app flavor of https://github.com/fp101fs/spotify-ytm-hybrid-player:
1. Clone or pull https://github.com/fp101fs/spotify-ytm-hybrid-player.git and check that JDK 21, Android SDK 36, and `adb` are available.
2. In `mobile/`, run `npm install`, `./scripts/sync-frontend.sh`, `./scripts/sync-backend.sh`, `npx cap sync android`, and `cd android && ./gradlew assembleDebug`.
3. If an Android device is connected via `adb devices`, install `mobile/android/app/build/outputs/apk/debug/app-debug.apk` with `adb install -r`; otherwise give me the built APK path.
```

---

## Features

- **3-pane shell**: library sidebar, main view with search, Back/Forward history and mood chips, and a collapsible Up Next / Radio Mix / Track Info drawer.
- **Start Mix anywhere**: endless radio from a track, artist, album, mood chip, playlist or search query.
- **Mix tuning chips**: All, Familiar, Discover, Deep Cuts, Upbeat, Chill. Upcoming tracks re-rank without interrupting playback.
- **Recommender**: artist and collaborator affinity, genre/album/era clustering, audio-feature similarity, your plays/likes/skips, and anti-repetition.
- **Player**: dual-deck equal-power crossfade (0–12 s) with gapless standby preloading, automatic leading/trailing silence trimming when crossfade is active (via per-deck pre-gain Web Audio analysers, with native HTML5 volume fallback on Safari/WebKit), automatic queue replenishment when fewer than 3 tracks are left, keyboard shortcuts (press `?`), MediaSession controls.
- **Home dashboard**: Your Supermix, Daily Mix 1–3, On Repeat, Rediscover, Jump Back In.
- **Artist, album and song pages** with top tracks, discography and "Similar in Your Library".
- **Omni-search** over songs, artists, albums, genres and moods, with a Top Result card and "Start Search Mix".
- **Bring your own music**: "+ Add Music" in the sidebar (or the "+" in Your Library, or the Home empty state) adds a folder or files (`.mp3`, `.flac`, `.wav`, `.m4a`, `.ogg`, …); drag and drop works anywhere. Custom playlists and Liked Songs included. See [Your own music](#your-own-music).
- **YouTube music videos**: paste any YouTube link to add the video as a song; it crossfades and mixes like the rest, and the playbar's **Video** button shows the video in sync. See [YouTube videos](#youtube-videos).
- **Visualizer**: plays above the main view by default. Pulseon's five looks (Bars, Circle, Waveform, Particles, Galaxy; ported from [Pulseon](https://github.com/independent-coder/Pulseon), MIT) plus 100 MilkDrop presets via [butterchurn](https://github.com/jberg/butterchurn) (MIT, bundled in `vendor/`, loaded the first time you pick one; needs WebGL 2). Click or tap it for the next look (on touch, the first tap shows the controls). The overlay has previous/next, a look picker, play/pause, full screen, a draggable and resizable floating window, and ✕ to close. The switch under XFADE in the player flips between the visualizer (♪) and the YouTube video (▶︎) for YouTube songs. On Safari the visualizer animates but can't react to the music (Safari plays without Web Audio here).
- **Optional online lookup** (Settings, off by default): fills in missing artist, album and cover art for imported songs from MusicBrainz, Cover Art Archive and iTunes Search. No accounts or keys; your audio never leaves the device.

## Your own music

- **Instant import**: tracks show up straight away from their file names and can be played at once. Tags, duration and cover art fill in the background, reading only the bytes the tags need. A progress bar (and a pill above the playbar while you browse elsewhere) shows how far along it is, with Cancel; a summary toast lists any skipped or duplicate files.
- **No-copy folders (Chrome/Edge)**: "Add a folder…" keeps a handle to the folder and stores only metadata, so audio plays straight from disk. After a reload, use **Reconnect folder** to grant access again and **Rescan** to pick up added or removed files.
- **Copied imports (Safari, Firefox, drag and drop, "Add files…")**: the audio is copied into the browser's IndexedDB.
- Local Files shows which mode each source uses. Everything stays on your device.
- On phones the Add Music menu is a bottom sheet; "Add a folder…" is hidden where the browser can't pick folders.

## YouTube videos

- Open **YouTube videos** in Your Library and paste a watch, youtu.be, Shorts, embed, live or music.youtube.com link (or a bare video ID). Any video can be added. The title, channel and length are looked up from YouTube.
- **Notice:** only add videos you have the right to play. Public-domain and Creative Commons music is a safe choice. The app shows this as a notice and doesn't check licenses.
- A few public-domain and Creative Commons videos are offered as suggestions, with credits. They are listed in `yt-allowlist.json` (`id`, `title`, `artist`, plus optional `license`, `source`, `album`, `genre`, `moods`, …).
- Sound goes through the app's server (`/api/yt`, using `@distube/ytdl-core`), so crossfade, mixes and MediaSession work. **Video** shows a muted copy that follows the audio, with captions when YouTube has them.
- YouTube videos only ever play through the app's server (ytdl-core), never YouTube's own player. Without the server (plain static hosting), or when YouTube blocks it (for example "Sign in to confirm you're not a bot", which Vercel gets on every signed-out request), the app shows the error and, where cookies would help, an "Add YouTube cookies" button.
- **YouTube Music search & Home section pills.** Home sections are organized as pills right below the top bar (**YouTube Music**, **Mixes**, **Jump Back In**, **On Repeat**), with **YouTube Music** selected by default so only one section shows at a time. Typing in the top search bar searches YouTube Music songs (`/api/yt/search`) with autocomplete suggestions (`/api/yt/suggest`, arrow keys + Enter), hiding the mood chips, visualizer stage, hero banner, and Home shelves so results appear directly below the search bar. Tap a row in **YouTube Music** to play it right away (it's added to YouTube videos). The ⋮ menu offers Play next, Add to YouTube videos, and Open on YouTube.
- **Audio only** (on by default, switch in the YouTube Music section) plays YouTube tracks as sound only. Turn it off to have the music video open with each YouTube track.
- **Bot check fix: YouTube cookies.** The bot-check error offers **Add YouTube cookies** (also a 🍪 button under "Add YouTube video"). The modal walks through installing [Cookie-Editor](https://chromewebstore.google.com/detail/cookie-editor/hlkenndednhfkekhgcdicdfddnkalmdm), signing in on YouTube, and clicking **Export → JSON**. Paste the export into the dashed box, or drop or choose a saved file. It also accepts a Netscape `cookies.txt` or a raw `Cookie` header. Use a spare Google account.
  - The server (`POST /api/yt/cookies`) keeps only the youtube.com sign-in cookies. It returns them to the browser as HttpOnly, SameSite=Strict cookies on `/api/yt`, and the server stores nothing, so it works the same on Vercel and with `npm start`. `DELETE /api/yt/cookies` (**Remove saved cookies**) forgets them.
  - Expired cookies give a `COOKIE_EXPIRED` error, which clears them and offers the modal again.
  - Avoid the extension named "EditThisCookie": the original was removed from the Chrome Web Store, and the one now using that name is a reported credential-stealing copycat.
- Only the added video IDs and their titles are saved in the browser. Thumbnails and the fallback player load from Google (`i.ytimg.com`, `youtube-nocookie.com`).

## Play YouTube on the deployed site (yt-dlp extension)

YouTube blocks the Vercel server, so on the deployed site YouTube audio can come from yt-dlp on your own computer (macOS or Linux) instead:

1. Click **Install Extension** in the left menu (it downloads the bundled `yt-dlp-chrome-extension.zip` directly from the site and opens a step-by-step install modal) and finish its one-time setup tab (works on both macOS and Linux; Flatpak Linux browsers need a quick quit & reopen once after setup).
2. Reload the site — the left menu button turns into **Extension Installed** with a green checkmark (clicking it opens the extension popup). Press play and the extension asks yt-dlp for the audio stream, which plays straight from YouTube on your own IP. Crossfade, mixes and the visualizer keep working.

It runs on `slopifi.vercel.app`, `localhost` and `127.0.0.1`. If the extension itself is unreachable, playback falls back to `/api/yt/stream` when the server is available; unavailable or age-restricted videos report YouTube's error directly and are skipped on background preloads. Rapid track switching cancels stale async resolutions so the latest pick always wins. Search, radio and the **Video** view still use `/api/yt`.

## Auto-downloads

- When a YouTube song starts playing (`npm start` only), it and the next song in Up Next are saved to `downloads/` as regular files: `Artist - Title [videoId].m4a`, tagged with artist and title when `ffmpeg` is installed. Files that already exist (matched by video ID) are skipped.
- Saved songs join your Library with a ↓ mark, and their audio plays straight from disk: it starts instantly and works offline.
- **Settings → Downloads** has an on/off switch and two sliders: **Space for downloads** (the most the folder may hold, default 5 GB) and **Always keep free on disk** (default 10 GB, never less than 1 GB). The server checks the real free space (`statfs`) before each download. When a limit would be crossed, new songs are skipped and nothing is deleted.
- Set `SPOTTUBE_DOWNLOADS_DIR` to use another folder. Downloads are off on Vercel.

## Run locally

Needs Node 22.22.2 or newer.

```bash
npm install            # one dependency: @distube/ytdl-core (for YouTube videos)
npm run build          # regenerate tracks.json from songs/ and Images/
npm start              # app + /api on http://127.0.0.1:5500 (PORT/HOST to change)
```

`npm run start:static` (Python's static server) also works, without YouTube videos.

### One-click updates

If you got the app with `git clone`, **Settings → Updates** keeps it current. The app checks GitHub each time it loads, and a green dot on the Settings gear means an update is ready. **Update now** pulls the latest code, runs `npm install` if the dependencies changed, restarts the server and reloads the page.

- It's fast-forward only (`git pull --ff-only`). If you've edited files or made commits locally, git refuses, nothing changes and Settings shows why.
- It needs `npm start` (the server restarts itself) and Git on your PATH. The section is hidden on Vercel and with `start:static`.

## Android app (v1.1.2)

The Android APK is a **debug build for testing**, not a release. Download `spotify-ytm-v1.1.2-debug.apk` from the [v1.1.2 release](https://github.com/fp101fs/spotify-ytm-hybrid-player/releases/tag/v1.1.2) and install it on the phone.

- **v1.1.2:** fixes the Android "16 KB page size" compatibility notice on launch. All native libraries are 16 KB aligned, which Google Play requires. The APK now ships only `arm64-v8a` and `x86_64`, so 32-bit phones are no longer supported. `versionCode` 3.
- **v1.1.1:** fixes the Settings dialog. After pressing DONE, the screen stayed untappable (playback kept running). Closing a dialog now releases the page properly.
- **v1.1.0** (tag `v1.1.0`) was the first point where the app runs as an Android APK.

- The APK wraps the same front-end and runs the same YouTube backend on the phone (nodejs-mobile, Node 18.20.4). The app serves the front-end from `127.0.0.1:8787`, next to `/api/yt`.
- Verified on a Pixel 8: the app loads, search and track info work, and a YouTube track plays through the stream proxy.
- Not yet: local music storage on the phone (`songs/` is not copied), downloads, and a release-signed build. The YouTube engine is still `@distube/ytdl-core`; yt-dlp is planned next.
- Cleartext HTTP is allowed for loopback only, for the spike.

Build (needs JDK 21 and Android SDK platform/build-tools 36):

```bash
cd mobile
npm install
./scripts/sync-frontend.sh   # copies the front-end into www/nodejs/public
./scripts/sync-backend.sh    # copies the YouTube backend into www/nodejs
npx cap sync android
cd android && ./gradlew assembleDebug   # app/build/outputs/apk/debug/app-debug.apk
```

## Add songs to the built-in catalog (optional)

The repo ships with **0 included songs** (`songs/` is empty and `tracks.json` has `totalTracks: 0`). If you want to bundle static tracks into a deploy:

1. Put audio in `songs/` named `Title-Artist.mp3` (several artists: `Title-Artist A, Artist B.mp3`).
2. Put the cover in `Images/` named `Title.jpeg`.
3. Run `npm run build` to rebuild `tracks.json`. Vercel runs the same command on every deploy.

Songs you import in the browser don't need any of this; they stay on that device only.

## Deploy

Click the button above, or with the Vercel CLI: `vercel --prod`. `vercel.json` sets the build command (`node scripts/build-catalog.js`), serves the repo root as static output, and adds `Accept-Ranges` and long-cache headers for `songs/` and `Images/`. `api/yt.js` deploys as a Vercel function (60 s, 1 GB). YouTube bot-checks Vercel's servers, so YouTube playback there needs YouTube cookies (see above). Export them from a private window and close it afterwards, or YouTube signs them out.

## Tests

```bash
npm test               # node --test, YouTube is mocked (no network)
npm run test:yt        # optional live check against YouTube
```

## Project layout

| File | Role |
| --- | --- |
| `index.html`, `style.css` | 3-pane shell and styles |
| `script.js` | UI wiring, views, `window.SpotTubeShell` |
| `player.js` | crossfade audio engine, shortcuts, MediaSession |
| `queue.js` | Start Mix radio generator and queue |
| `recommender.js` | scoring engine |
| `storage.js` | taste, telemetry, playlists, IndexedDB audio |
| `library.js` | local import, tag parsing, playlists |
| `metadata-lookup.js` | optional MusicBrainz / Cover Art Archive / iTunes lookup |
| `youtube.js` | YouTube link parsing, suggestions, tracks (browser + server) |
| `downloads.js`, `api/_lib/downloads.js` | auto-downloads: playback trigger + Settings (browser), file saving and disk checks (server) |
| `api/yt.js`, `api/_lib/` | `/api/yt` function: info, audio/video streams, captions, YouTube Music search/suggest, YouTube cookies (`yt-cookies.js`) |
| `yt-allowlist.json` | suggested YouTube videos and their credits |
| `scripts/dev-server.js` | local server for the app and `/api`; restarts itself after an update |
| `app-update.js`, `scripts/updater.js` | one-click updates: Settings button (browser), git pull + npm install (server) |
| `scripts/build-catalog.js` | builds `tracks.json` |
| `yt-dlp-chrome-extension.zip` | bundled Chrome/Brave playback extension (`v1.4.0`, macOS + Linux) served directly from the site |
| `mobile/` | Capacitor + nodejs-mobile Android project (debug APK); `mobile/scripts/` copies the front-end and backend in |

## Web app changelog

- **v1.2.0:**
  - Search results now render directly below the search bar (hiding mood chips, visualizer stage, search hero banner, and Home shelves while searching) and reset the category tab on new searches.
  - Home sections are now pills right below the top bar (**YouTube Music**, **Mixes**, **Jump Back In**, **On Repeat**) with **YouTube Music** first.
  - Added a left-nav **Install Extension** / **Extension Installed** (green checkmark) button with a bundled `yt-dlp-chrome-extension.zip` (`v1.4.0`, macOS + Linux + Flatpak) download, step-by-step install modal, and one-click popup open when installed.
  - Fixed async track-switch races in `player.js`, stopped background preload retry loops on unavailable YouTube videos, and scoped `/api/yt/stream` fallback to localhost so Vercel surfaces real extension errors.

## Credits

Built on [JustJ01/Spotify-UI-Clone](https://github.com/JustJ01/Spotify-UI-Clone). Not affiliated with Spotify or YouTube. No songs are bundled in this repository; you are responsible for the local files and YouTube videos you add.
