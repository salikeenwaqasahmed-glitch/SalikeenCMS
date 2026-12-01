# PROJECT_MEMORY

## Current state
- Kotlin + Jetpack Compose Android app (branch `kotlin-compose`), Hilt, Room (DB version 3, already in use on devices), Firebase Auth (email/password) + Firestore.
- Firestore collections: `users/{uid}` (UserSession: name, email, role, gender, avatar — `avatar` unused in UI), `saliks/{id}` (Salik.toMap/fromMap), areas, bazams, `delete_saliks`.
- Offline-first: edits go to Room + `SyncQueue`; `SyncService.pushSalikFromLocal` pushes, updates use `SetOptions.merge()`.
- PII fields in salik docs are encrypted via `FieldCrypto.PII_KEYS` (allowlist).
- No image-loading library in the project yet.
- Salik `createdDate`/`modifiedDate` (ISO date strings) are shown on the profile; directory can filter by date added range.
- Flavors: dev (`com.example.salik_management_system.dev`, Firebase `salikeencms`), prod (`com.example.salik_management_system`, Firebase `salikeencms-prod`). App `versionCode = 1`, `versionName = "1.0.0"`.

## Pending / open decisions

### Salik profile photo (planned 2026-11-26, NOT implemented — do later)
Scope: photos only for Saliks (members), not for app users.

Agreed flow:
1. On `SalikProfileScreen`, tapping the avatar circle (only users allowed to edit that salik) opens a dialog: Camera / Gallery / Paste Drive link / Remove.
2. Camera (`ActivityResultContracts.TakePicture` via existing FileProvider, no CAMERA permission) or Gallery (`PickVisualMedia`, no storage permission). Image is resized to ~512px JPEG and saved locally at `filesDir/salik_photos/<salikId>.jpg`.
3. Room stores the path in a local-only column `local_image_path` (never sent to Firestore); salik queued as `pendingUpdate`. Profile shows local file first, then URL, then the existing letter placeholder.
4. On sync, before pushing the salik: upload local file to the single central Google Drive, get file ID, build `https://drive.google.com/uc?export=view&id=<ID>`, put it in payload as `profileImageUrl`, push, then clear `local_image_path` and delete the local file. On failure keep it queued and retry next sync.
5. Other devices only load from `profileImageUrl` (Coil `AsyncImage`), fallback to letter placeholder on empty/invalid URL.
6. "Paste Drive link" converts `drive.google.com/file/d/<ID>/...` or `open?id=<ID>` to the direct `uc?export=view&id=<ID>` URL and saves it directly.

Planned code changes:
- `Salik`: add `profileImageUrl` (toMap/fromMap, Firestore key `profileImageUrl`, not in PII_KEYS) and `localImagePath` (domain/entity only, not in toMap).
- `LocalSalikEntity` + `Mappers.kt`: both fields.
- Room 3 -> 4: `MIGRATION_3_4` adds `profile_image_url TEXT NOT NULL DEFAULT ''` and `local_image_path TEXT NOT NULL DEFAULT ''`; register in `DatabaseModule`; add 3->4 test in `AppDatabaseMigrationTest`.
- `SalikRepository`: `setLocalPhoto`, `setPhotoUrl`, `removePhoto` with same permission checks as `update()`. Note `update()` copies an explicit field list, so the photo fields are preserved by normal edits.
- `SyncService`: upload step before push; `cacheSalik` and pull merge must keep `local_image_path` while set.
- New `core/drive/DriveImageUploader.kt`, new `SalikPhotoDialog.kt`, `files-path` for `salik_photos` in `res/xml/export_paths.xml`.
- Gradle (user approved): Coil 3 (`coil-compose`, `coil-network-okhttp`); bump `versionCode` to 2, `versionName` to `"1.0.1"`.

Open decision — how to upload to ONE central Drive for all users (no per-user Google consent):
- Option 1 (recommended, free): Google Apps Script web app under the central Google account ("Execute as: Me"). App POSTs the image + Firebase ID token; script verifies token via identitytoolkit `accounts:lookup`, saves into a "Salik Photos" folder, shares "anyone with link: view", returns file ID. Script URL goes in `AppConfig` per flavor. Needs explicit OK because the script is JavaScript (~40 lines, lives in script.google.com, not in repo).
- Option 2: Firebase Storage instead of Drive (all Kotlin, single bucket like the DB) — requires Blaze plan.
- Rejected: service account key in the APK (extractable = full Drive access; service accounts also get `storageQuotaExceeded` on normal Gmail Drive). Per-user Drive OAuth rejected by user (want single shared Drive).

## Project rules & gotchas
- Room DB version 3 is already in use: any schema change needs a new version + migration (never edit existing migrations).
- Ask before any Gradle file change or Gradle task run.
- Drive `uc?export=view` links can be rate-limited by Google; files must be shared "anyone with link".
- Never ship the Firebase Admin service account JSON in the app. The dev key `95ec6381…` was pasted in chat on 2026-11-27 and should be rotated.
- Package name starts with `com.example` — Play Store rejects this; change it before creating prod OAuth/Play listing.

## Change log
- 2026-11-26: Created this file. Recorded the Salik profile photo plan (camera/gallery -> local -> upload to central Drive on sync -> URL in Firestore) as pending. No code changed.
- 2026-11-27: Salik profile now shows "Added on" (`createdDate`) and "Last updated" (`modifiedDate`) under Location & Bazam. Directory got a "Date added" chip opening a Material3 `DateRangePicker` (OK / Clear / Cancel); filter is inclusive on `createdDate`, hides saliks with blank/invalid dates while active (`SalikListFilters.addedFrom/addedTo`, `matchesAddedRange`, `setAddedRange`). No DB/Gradle change. Unit test added in `SalikListFiltersNavTest`. Not compiled yet (user to build).
