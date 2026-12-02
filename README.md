# Nightmare File Manager (NFM)

Nightmare File Manager is an Android-native file manager project. The first milestone focuses on local files and a responsive layout for phones, tablets, and desktop-sized Android screens.

## Core 0.1.0

- Pick a storage folder using Android Storage Access Framework (SAF).
- Keep access through persisted SAF permissions.
- Browse folders and files.
- Open files with compatible apps installed on the device.
- Refresh the current folder listing.
- Search by name and sort by name, extension, or size.
- Create folders, rename items, and delete items.
- Open files with compatible installed Android apps.
- Copy and move files or folders recursively through SAF.
- Avoid overwriting by generating a unique destination name for conflicts.
- Long-press to select multiple items.
- View file type, size, modified time, and write access.
- Adaptive two-pane layout on wide screens.
- Dark charcoal theme with purple and red accents.
- No accounts, ads, analytics, or tracking.

## Planned milestones

1. Core local file operations and build verification.
2. Copy/move queue and conflict handling.
3. FTP, FTPS, and SFTP connections.
4. SMB and WebDAV.
5. Archive viewer and text/code editor.
6. Optional advanced integrations after the core is stable.

Network protocols are not implemented in 0.1.0. No remote connection screen should be treated as functional until its protocol implementation is merged and tested.

## Build

Open the project in Android Studio with JDK 17, install Android SDK 35, and sync Gradle. Run the `app` configuration or execute:

```bash
gradle assembleDebug
```

Requirements:
- Android 8.0 (API 26) or newer.
- JDK 17.
- Android SDK 35.
- Android Gradle Plugin 8.7.3.

## Package

`dev.minecraft.nightmarefilemanager`

## Status

The Android debug build is verified by GitHub Actions. The project is still in early development and requires real-device testing before it can be considered stable. Version-tag pushes (`v*`) publish an automated GitHub pre-release containing the debug APK.
