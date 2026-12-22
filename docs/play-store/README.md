# Google Play release

Everything needed to put Last Footstep on Google Play.

- [listing.md](listing.md): store listing text, category, contact, graphics list
- [app-content.md](app-content.md): privacy policy, data safety, content rating and audience answers
- [graphics/](graphics): icon, feature graphic, phone screenshots
- [Privacy policy](https://nikhil914.github.io/last-footstep/privacy/): hosted page to link from the console

## The upload file

Every push to `main` builds `last-footstep-vX.Y.Z.aab`, signed with the release key from the repository secrets, and attaches it to the GitHub Release next to the APK. It is also uploaded as the `last-footstep-release-aab` workflow artifact. Upload that `.aab` to Play.

The release key in the repository secrets is the **upload key**. Play App Signing keeps its own app signing key. Keep the keystore file and its passwords backed up: losing the upload key means asking Google support to reset it.

Each upload needs a higher `versionCode` than the last one (`androidApp/build.gradle.kts`). Bump `versionCode` and `versionName` together.

## Steps in Play Console

These need you, in the browser. Do them in order.

1. **Developer account.** Sign up at https://play.google.com/console (one-time 25 USD fee, identity verification). A personal account is fine.
2. **Create app.** Name "Last Footstep", default language English (United States), type Game, Free. Accept the declarations.
3. **App content.** Fill in each section with the answers in [app-content.md](app-content.md): privacy policy, ads, app access, content rating, target audience, data safety, advertising ID, government apps, financial features, health.
4. **Store listing.** Paste the text from [listing.md](listing.md). Upload the icon, feature graphic and the five phone screenshots from [graphics/](graphics). Set category Puzzle and your contact email.
5. **Play App Signing.** Accept the default (Google generates and keeps the app signing key). The first `.aab` you upload sets the upload key.
6. **Closed test (required for new personal accounts).** Testing > Closed testing > create a track, upload the `.aab`, add at least 12 testers (an email list or Google Group), roll it out, and share the opt-in link. At least 12 testers must stay opted in for 14 days in a row before you can apply for production.
7. **Apply for production.** After the 14 days, Dashboard > Apply for production access and answer the short questions about your test.
8. **Production release.** Once approved: Production > Create new release, upload the latest `.aab`, add release notes, choose countries, send for review. First reviews usually take a few days.

If your account is an organization account (D-U-N-S number), steps 6 and 7 are not required: you can release to production directly.

## Checks before each upload

- Target SDK is 36 (`gradle/libs.versions.toml`). Google Play requires new apps and updates to target API 36 since 31 August 2026. Expect the requirement to move to API 37 around August 2027.
- `versionCode` is higher than the last uploaded one.
- The Build workflow passed and the release has a `.aab` attached.
- If anything adds network, ads or analytics, update [app-content.md](app-content.md), the data safety form and the privacy policy first.
