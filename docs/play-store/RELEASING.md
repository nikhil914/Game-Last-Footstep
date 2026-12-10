# Releasing to Google Play

## How a release reaches Play

1. Bump both `versionName` and `versionCode` in `androidApp/build.gradle.kts`. Play rejects any bundle whose `versionCode` it has already seen, on any track.
2. Merge to `main`. The Build workflow signs the APK and AAB with the release key and creates the GitHub release `vX.Y.Z`.
3. Because `vX.Y.Z` did not exist before that run, the same run uploads the AAB to the **internal testing** track.

Later pushes that keep the same `versionName` only refresh the GitHub release files. They never upload to Play.

To send the current `main` build to Play by hand (for example after the first setup, or when an upload failed): Actions > Build > Run workflow, tick **Also upload this build's AAB to Play internal testing**. The `versionCode` must still be new to Play.

Nothing is uploaded when the build is signed with the debug key (release signing secrets missing) or when the two variables below are not set.

Promoting a build from internal to closed testing or production stays a manual step in Play Console.

## One-time setup

The upload signs in to Google Cloud with Workload Identity Federation, the same way as MicroMind. No key file is stored in GitHub: Google trusts a short-lived token that GitHub issues for this repository only.

The Google Cloud project, the `play-upload` service account and the `github` identity pool from the MicroMind setup can be reused. Only a new provider for this repository and one binding are needed.

1. Open [Google Cloud Console](https://console.cloud.google.com) in the project used for MicroMind, open **Cloud Shell** (the `>_` icon at the top right) and run, replacing `PROJECT_ID`:

   ```bash
   PROJECT_ID=your-project-id
   REPO=nikhil914/Game-Last-Footstep
   gcloud config set project "$PROJECT_ID"
   PROJECT_NUMBER=$(gcloud projects describe "$PROJECT_ID" --format='value(projectNumber)')

   gcloud iam workload-identity-pools providers create-oidc last-footstep \
     --location=global --workload-identity-pool=github \
     --issuer-uri="https://token.actions.githubusercontent.com" \
     --attribute-mapping="google.subject=assertion.sub,attribute.repository=assertion.repository" \
     --attribute-condition="assertion.repository=='$REPO'"
   gcloud iam service-accounts add-iam-policy-binding \
     "play-upload@$PROJECT_ID.iam.gserviceaccount.com" \
     --role=roles/iam.workloadIdentityUser \
     --member="principalSet://iam.googleapis.com/projects/$PROJECT_NUMBER/locations/global/workloadIdentityPools/github/attribute.repository/$REPO"

   echo "GCP_WORKLOAD_IDENTITY_PROVIDER=projects/$PROJECT_NUMBER/locations/global/workloadIdentityPools/github/providers/last-footstep"
   echo "PLAY_SERVICE_ACCOUNT=play-upload@$PROJECT_ID.iam.gserviceaccount.com"
   ```

   Starting from a fresh Google Cloud project instead: enable **Google Play Android Developer API**, then also run `gcloud iam service-accounts create play-upload` and `gcloud iam workload-identity-pools create github --location=global` before the commands above.

2. Play Console > **Users and permissions**: open the `play-upload@...` user, **App permissions** > **Add app** > Last Footstep, allow **Release apps to testing tracks**, and save. (If the user does not exist yet, invite the service account email first.)

3. GitHub: repo Settings > Secrets and variables > Actions > **Variables** tab. Add `GCP_WORKLOAD_IDENTITY_PROVIDER` and `PLAY_SERVICE_ACCOUNT` with the two values printed above. They are not secrets.

4. Optional variable `PLAY_RELEASE_STATUS`: the upload creates a `completed` (rolled out) internal release by default. While the app has never been rolled out on any track, Play only accepts `draft` releases from the API; set the variable to `draft` until then, and roll the draft out by hand in Play Console.

The four `RELEASE_*` signing secrets are already set. The key they hold is the Play **upload key**, so it must stay the key the first bundle was uploaded with.

## Checks when an upload fails

- `APK specifies a version code that has already been used`: bump `versionCode`.
- `The caller does not have permission`: the service account lacks Last Footstep in Play Console app permissions, or the permission change has not reached the API yet (it can take up to a day).
- `Only releases with status draft may be created on draft app`: set `PLAY_RELEASE_STATUS` to `draft`.
- `Package not found`: Play only accepts API uploads after the first bundle was uploaded by hand, which is already done for `com.lastfootstep`.

## In-app updates

Players on an older Play build are offered the new version on launch. By default it downloads in the background and the map shows a "Restart" card once it is ready. A player who taps "not now" is asked again after 3 days, or straight away when a newer version is out.

A release with in-app update priority 4 or 5 blocks the game until it is installed. Play Console has no field for priority; it can only be set when the bundle is uploaded through the API (`inAppUpdatePriority` on `r0adkll/upload-google-play`). The upload in `build.yml` leaves it at 0, so every update is the background kind.

In-app updates only work for builds installed from Play. To try one, use internal app sharing or an internal testing build with a lower `versionCode` than the newest one on that track.
