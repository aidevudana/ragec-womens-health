# Ragec Women's Health — Android app

Native Kotlin + Jetpack Compose app for ragec.lk articles and the @rageclk
YouTube channel. No WebView — article content is parsed from the WordPress
REST API and rendered as native Compose text/image blocks.

## Stack (all stable, no betas/RCs)

- Kotlin 2.2.20, AGP 8.7.3, Gradle 8.9
- Jetpack Compose (BOM 2026.02.00) + Material 3
- Retrofit 2.11 + Moshi for the WordPress REST API
- Jsoup for parsing post HTML into native content blocks, and for parsing the
  YouTube channel's public RSS/Atom feed (no API key needed for videos)
- Room for offline bookmarks
- Coil for image loading
- Navigation Compose

`minSdk = 24` (Android 7.0+), which covers roughly 95% of active Android
devices. `targetSdk = 35`.

## Before you build

1. **WordPress site**: uses the default REST endpoints — no plugin needed,
   as long as ragec.lk has REST API enabled (default on all WordPress sites
   unless explicitly disabled). Confirm by visiting
   `https://ragec.lk/wp-json/wp/v2/posts` in a browser.
2. **YouTube channel ID**: the Videos tab reads the channel's free public RSS
   feed (`youtube.com/feeds/videos.xml?channel_id=...`) — no API key, no
   quota. It needs the permanent `UC...` channel ID, not the `@rageclk`
   handle. Find it once:
   - Visit `youtube.com/@rageclk` in a browser, right-click → **View Page
     Source**, then search (Ctrl/Cmd+F) for `"channelId"` — it's right next
     to it, a 24-character string starting with `UC`.
   - Or use any free handle-to-ID lookup tool online.
   - Put it in `RagecApplication.kt`, replacing
     `"UC_REPLACE_WITH_RAGECLK_CHANNEL_ID"`.
   - Trade-off of the RSS approach: no view counts or exact durations (not
     in the feed), and only the 15 most recent uploads — fine for a "recent
     videos" tab; switch to the YouTube Data API later if you need more.
3. **App icon**: a placeholder adaptive icon is included. Replace it via
   Android Studio's Image Asset tool (`res > New > Image Asset`) with your
   real Ragec logo, and it'll auto-generate the legacy (pre-Android 8)
   launcher icons too.

## Get a built APK without installing anything locally

This project includes `.github/workflows/build-apk.yml`. Push it to a GitHub
repo (public or private, `main` branch) and it will:

1. Spin up a fresh Ubuntu runner
2. Install JDK 17, the Android SDK, and Gradle 8.9
3. Run `gradle assembleDebug`
4. Upload the resulting `.apk` as a workflow artifact

To get the file: **GitHub repo → Actions tab → latest "Build debug APK" run →
Artifacts → `ragec-womens-health-debug-apk`**. Download, unzip, install on
a device (enable "install unknown apps" for your file manager/browser first).

Note: the repo doesn't include the Gradle wrapper binary (`gradle-wrapper.jar`)
since it couldn't be fetched in the environment that generated this scaffold.
The CI workflow works around this by installing Gradle directly rather than
calling `./gradlew`. If you open the project in Android Studio, it will offer
to regenerate the wrapper automatically on first sync — accept that, and
`./gradlew` will work locally too from then on.

## Open and run

1. Open the `RagecWomensHealth` folder in Android Studio (Ladybug or newer).
2. Let Gradle sync — everything is pinned to stable versions in
   `gradle/libs.versions.toml`, so no manual SDK/tool installs should be
   required beyond Android Studio's own SDK manager prompts.
3. Run on any device/emulator running Android 7.0+.

## What's built

- **Home** — featured article + feed, pulling `/wp-json/wp/v2/posts?_embed`.
- **Article detail** — native rendering of headings, paragraphs, lists, and
  inline images from the post's HTML; bookmark + share actions.
- **Videos** — recent uploads from `@rageclk`, tapping opens the video in
  the YouTube app.
- **Saved** — offline-cached bookmarked articles (Room).
- **Profile** — basic app info screen.

## Next steps worth doing before a Play Store release

- Add pull-to-refresh and pagination on Home (the API layer already supports `page`).
- Add a category filter chip row on Home using `getCategories()`.
- Replace the placeholder launcher icon with the real Ragec brand mark.
- Add a proper offline article cache (currently only bookmarked articles
  are stored; the main feed needs network each time).
- If you outgrow the RSS feed's 15-video limit or want view counts/duration
  badges, swap `VideoRepository` back to the YouTube Data API v3 (needs a
  restricted API key from Google Cloud Console) — the rest of the Videos
  screen doesn't need to change.
