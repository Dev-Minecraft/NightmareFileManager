# Nightmare File Manager (NFM)

Nightmare File Manager is an Android-native file manager with a dark charcoal interface and purple/red accents. The 0.1.0 pre-release focuses on local storage through Android's Storage Access Framework (SAF).

## Features

- Select a storage folder and retain its SAF access permission.
- Browse folders and files.
- Search by name and sort by name, extension, or size.
- Open files with compatible apps installed on Android.
- Create folders, rename items, and delete items with confirmation.
- Long-press to select multiple items.
- Copy and move files or folders recursively through SAF.
- Avoid overwriting existing items by generating unique destination names.
- Refresh the current folder listing.
- View file type, size, modified time, and write access.
- Adaptive two-pane layout on wide screens.
- Dark theme with purple and red accents.
- No accounts, ads, analytics, or tracking.

## Planned milestones

1. Background copy/move queue with progress and cancellation.
2. FTP, FTPS, and SFTP connections.
3. SMB and WebDAV.
4. Archive viewer and text/code editor.
5. Optional advanced integrations after the core is stable.

Remote protocols are not implemented in 0.1.0. No remote connection screen should be treated as functional until its implementation is merged and tested.

## Build

Open the project in Android Studio with JDK 17 and Android SDK 35, then run:

```bash
gradle :app:assembleDebug
```

Requirements:
- Android 8.0 (API 26) or newer.
- JDK 17.
- Android SDK 35.
- Android Gradle Plugin 8.7.3.

## Package

`dev.minecraft.nightmarefilemanager`

## Release status

Version 0.1.0 is an early pre-release. GitHub Actions builds the debug APK and publishes it as a GitHub pre-release. Test on real devices before treating it as stable.
