# Google Drive Integration — MCLand Launcher

MCLand Launcher keeps large binary artifacts (**compiled `MCLandLauncher.apk`**, **OpenJDK 8/17/21 ARM64**, and **LWJGL3/GL4ES/Zink/ANGLE native packs**) outside Git and serves them cleanly via Google Drive using [`DriveManifestClient.kt`](../app/src/main/java/com/mcland/launcher/data/DriveManifestClient.kt).

## Setup Steps
1. Create a Google Drive folder (e.g., `MCLand-Releases`).
2. Upload your runtime archives (`jre8-arm64.tar.xz`, `jre17-arm64.tar.xz`, `jre21-arm64.tar.xz`, `lwjgl3-natives-arm64.zip`) and set link sharing to **Anyone with the link → Viewer**.
3. Copy `runtime-manifest.template.json` to `runtime-manifest.json`, fill in each Google Drive `fileId` and `sha256`, upload it to Drive, and copy its direct URL:
   ```text
   https://drive.google.com/uc?export=download&id=<MANIFEST_FILE_ID>
   ```
4. Configure the manifest URL in either:
   - **In-app:** `Settings → Google Drive Runtime & APK Mirror → CHECK DRIVE MANIFEST`
   - **Build-time / GitHub Actions Variable:** `DRIVE_MANIFEST_URL` (injected into `BuildConfig.DRIVE_MANIFEST_URL`)
5. *(Optional CI auto-upload)* Add these GitHub repository secrets:
   - `GDRIVE_SERVICE_ACCOUNT_JSON` — service account JSON granted Editor access to the Drive folder
   - `GDRIVE_FOLDER_ID` — ID of `MCLand-Releases`

## Manual Upload Command
```bash
python3 drive/upload_to_drive.py \
  --file app/build/outputs/apk/release/MCLandLauncher.apk \
  --folder-id "$GDRIVE_FOLDER_ID" \
  --credentials drive/credentials.json \
  --update-manifest drive/runtime-manifest.template.json
```
