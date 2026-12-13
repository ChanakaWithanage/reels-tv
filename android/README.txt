Reel Test for Android TV  •  personal.reel.tv.test

Install Reel-Test.apk. This build runs independently on Google TV. Wi-Fi or Ethernet is required for streaming. Neither a computer nor wireless debugging is needed for ordinary use.

The Netflix tab opens public charts. Sri Lanka Trending Now comes from netflix.com/lk, weekly lists from netflix.com/tudum/top10, and US daily rankings from whats-on-netflix.com/most-popular. These are discovery lists only, not your Netflix account. Choose a title to search Cinejoy and LookMovie. A match is not guaranteed. Verify title and year before selecting.

Remote
• Select a show, season and episode with OK.
• Up opens seasons during episode playback. Back from playback opens episodes, then seasons, then results.
• Hold OK for playback options. Next/Previous and Channel Up/Down move between episodes on supported remotes.
• During automatic playback setup wait for the provider countdown before using playback controls. Manual input can stop automation.
• Press Back from chart-generated search results to return to Netflix charts.

Building
Use bash build.sh with Android SDK 34, JDK and zip. Set BT and JAR for custom Android build-tools and android.jar paths. The local Mac workspace has work/build-local.sh. Keep the original personal.jks private for future updates. Building without it generates a new key which cannot update an existing install. This source archive deliberately excludes the key.

Home now displays a featured title and scrollable poster shelves. Choose Sri Lanka or USA at the top. Search accepts a title, then All, Cinejoy or a LookMovie filter. Continue watching stores up to five unfinished playback links locally with a periodically sampled position. Hold OK on a recent card to remove it. Progress requires a seekable video with a readable duration of at least one minute. Selecting a recent episode opens its saved playback URL directly. To change seasons after opening a saved link, return to the show via search. Artwork, chart availability and resume support depend on the provider.

Version 1.3 is labeled Reel TV and updates personal.reel.tv.test. Cricket uses the embedded LiveXTV player. Fox Cricket HD and SD are first, followed by Willow feeds. OK opens controls, Up/Down adjust the player volume, Left/Right change quality, and Back returns to channels. Streams start unmuted but do not change system volume. A prolonged HD failure triggers one SD fallback. Channel availability and provider player behavior may change. Requires a current Android System WebView for frame controls.

The build downloads AndroidX WebKit 1.12.1 from Google's Maven repository, checks its SHA-256 and compiles the classes into the APK.
