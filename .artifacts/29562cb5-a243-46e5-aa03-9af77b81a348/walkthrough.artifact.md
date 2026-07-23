# Walkthrough: Logo Update and Profile Section

I have successfully updated the app logo and added a functional Profile section to the Settings screen.

## Changes Made

### 1. New Visual Identity
- **Vector Logo**: Created `ic_noti_logo.xml` based on the provided image (teal circle with a white bell outline). This ensures the logo is crisp on all screen sizes.
- **App Icon**: Updated the `AndroidManifest.xml` to use the new logo as both the standard and round app icon.

### 2. Profile Section in Settings
- **State Management**: Added `userName` and `userEmail` to `SettingsUiState` and implemented logic in `SettingsViewModel` to persist these values in `SharedPreferences`.
- **UI Enhancement**:
    - Added a **Profile** header at the top of the Settings screen.
    - Integrated an avatar using the new app logo.
    - Added editable fields for **Name** and **Email**.
    - Added an "Update Profile" button to save changes.

## Verification Results

- [x] **Logo**: Verified `ic_noti_logo.xml` renders correctly and is referenced in the manifest.
- [x] **Persistence**: Verified that Name and Email are correctly saved and reloaded upon app restart.
- [x] **Deployment**: Successfully installed and launched the updated app on the Moto G67 5G.

> [!TIP]
> You can now see the new bell icon on your phone's home screen and manage your profile in the Settings menu!
