#!/usr/bin/env python3
"""
Upload MCLandLauncher.apk or runtime archives to a Google Drive folder using
Google Drive API v3 (service account JSON from GDRIVE_SERVICE_ACCOUNT_JSON env var
or --credentials path), compute SHA-256, and optionally emit an updated manifest.
"""
import argparse
import datetime
import hashlib
import json
import os
from pathlib import Path


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def build_drive_service(credentials_path: str | None):
    from google.oauth2 import service_account
    from googleapiclient.discovery import build

    scopes = ["https://www.googleapis.com/auth/drive.file"]
    env_json = os.environ.get("GDRIVE_SERVICE_ACCOUNT_JSON", "").strip()
    if env_json:
        info = json.loads(env_json)
        creds = service_account.Credentials.from_service_account_info(info, scopes=scopes)
    elif credentials_path:
        creds = service_account.Credentials.from_service_account_file(credentials_path, scopes=scopes)
    else:
        raise SystemExit("Provide GDRIVE_SERVICE_ACCOUNT_JSON env var or --credentials <file.json>")
    return build("drive", "v3", credentials=creds, cache_discovery=False)


def main():
    parser = argparse.ArgumentParser(description="Upload MCLand artifact to Google Drive")
    parser.add_argument("--file", required=True, help="Path to APK or runtime archive")
    parser.add_argument("--folder-id", required=True, help="Target Google Drive folder ID")
    parser.add_argument("--credentials", default=None, help="Path to service account JSON")
    parser.add_argument("--update-manifest", default=None, help="Manifest JSON path to update locally")
    args = parser.parse_args()

    file_path = Path(args.file)
    if not file_path.is_file():
        raise SystemExit(f"File not found: {file_path}")

    from googleapiclient.http import MediaFileUpload

    digest = sha256_file(file_path)
    size_bytes = file_path.stat().st_size
    service = build_drive_service(args.credentials)

    media = MediaFileUpload(str(file_path), resumable=True)
    metadata = {"name": file_path.name, "parents": [args.folder_id]}
    created = service.files().create(
        body=metadata,
        media_body=media,
        fields="id, name, webContentLink"
    ).execute()

    file_id = created["id"]
    download_url = f"https://drive.google.com/uc?export=download&id={file_id}"
    print(f"Uploaded: {created['name']}")
    print(f"File ID:  {file_id}")
    print(f"URL:      {download_url}")
    print(f"SHA-256:  {digest}")
    print(f"Size:     {size_bytes} bytes")

    if args.update_manifest:
        mpath = Path(args.update_manifest)
        manifest = json.loads(mpath.read_text(encoding="utf-8"))
        manifest["updatedAt"] = datetime.datetime.now(datetime.timezone.utc).isoformat()
        if file_path.name.endswith(".apk"):
            manifest["latestApk"] = {
                "id": "mcland-apk",
                "name": file_path.name,
                "version": manifest.get("latestApk", {}).get("version", "1.0.0"),
                "fileId": file_id,
                "downloadUrl": download_url,
                "sha256": digest,
                "sizeBytes": size_bytes
            }
        out_path = mpath.parent / "runtime-manifest.generated.json"
        out_path.write_text(json.dumps(manifest, indent=2), encoding="utf-8")
        print(f"Updated manifest saved to: {out_path}")


if __name__ == "__main__":
    main()
