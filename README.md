# Reel TV

[Website](https://reels-tv.pages.dev) · [Download the Google TV APK](https://reels-tv.pages.dev/Reel-TV.apk) · [Private stats](https://reels-tv.pages.dev/admin)

The responsive web client includes regional Netflix discovery, search, and a local My List. Movie and series searches open on the selected third-party site. Web playback and accounts are not hosted here. The Android TV app offers integrated controls, episode selection and local resume.

## Installation

Transfer the APK to your Google TV and open it with a file manager, or run `adb install -r public/Reel-TV.apk` with an authorized device. This is a sideloaded release of Reel Test (personal.reel.tv.test), not a Play Store listing. Verify the release checksum against the repository. Source and artwork availability depend on external services.

## Deployment

- Run `node test.mjs` with Node 23 or newer. Launch locally with Wrangler 4 after applying schema.sql to local D1.
- For independent deployments create a new D1 database, set its ID in wrangler.toml, then run `npx wrangler d1 execute reels-tv-metrics --remote --file schema.sql`. Set a long random dashboard key using `npx wrangler secret put ADMIN_KEY`. Deploy the API using `npx wrangler deploy`. Deploy the public website with `cd pages && npx wrangler pages deploy ../public --project-name reels-tv --branch main`. The existing Worker redirects legacy web links to Pages. Set the reporting endpoint in android/Main.java to your own domain before compiling a fork.
- Build the app with `cd android && bash build.sh` using Android SDK 34. The signing key is deliberately excluded. Keep your original key private for updates. Replace public/Reel-TV.apk with the signed output to distribute a new version.
- Catalog requests use Netflix public country charts, Netflix India and What's on Netflix for US and Indian daily rankings. An included snapshot provides fallback titles when the upstream pages change or fail to load. The browser loads artwork from third-party CDNs.

## Analytics

Off by default. Use Privacy & analytics in the site footer or Privacy on Google TV to enable. D1 stores a random device ID per browser or installation, UTC date, country, platform and foreground seconds. A separate aggregate table holds watched seconds by title, source clicks by title and APK link clicks, without device IDs. No IP addresses are written to D1. Cloudflare uses the connecting address for country estimation and rate limiting. A daily scheduled task removes records older than 30 calendar days. Playback timing is sampled and may undercount short sessions. Counts are approximate client reports, not authenticated logins, verified downloads or billing data. The admin page requires the Worker secret for all data requests.

## Cricket

Open /cricket for Fox Cricket and Willow. Channel and quality are shareable using /cricket?channel=willow&quality=sd. The page does not load the third-party iframe until the viewer selects the embedded player. Playback, sound controls, ads and availability are provider-dependent. LiveXTV links open the corresponding channel in another tab. The Android TV APK has additional in-app controls.

## Discovery and search

Edit source HTML in templates/ and run `node seo.mjs` to rebuild the public pages, sitemap and robots file. The four chart URLs include dated fallback lists. Cloudflare Pages middleware refreshes them from the chart Worker when available. The interactive site also requests live charts. Press / to search, then use arrows and Enter. Submit https://reels-tv.pages.dev/sitemap.xml in Search Console once ownership is verified.
