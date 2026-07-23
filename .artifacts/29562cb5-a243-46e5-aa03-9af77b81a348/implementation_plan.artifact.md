# Implementation Plan: Update Logo and Profile Section

The user wants to replace the current app logo with a provided bell icon and update the "profile section" of the app. Since a dedicated profile section doesn't exist, I will add one to the Settings screen.

## User Review Required

> [!IMPORTANT]
> **Profile Data**: I will add basic profile fields (Name and Email) to the Settings screen. These will be stored locally in `SharedPreferences` as there is currently no backend integration for user profiles.
> **Logo Implementation**: I will recreate the provided bell icon as a Vector Drawable to ensure it looks sharp at all resolutions.

## Proposed Changes

### Resources

#### [NEW] [ic_noti_logo.xml](file:///C:/Users/Kamalesh/OneDrive/Documents/notify/notify/app/src/main/res/drawable/ic_noti_logo.xml)
- Create a vector drawable representing the teal circle with a white bell outline.

#### [MODIFY] [AndroidManifest.xml](file:///C:/Users/Kamalesh/OneDrive/Documents/notify/notify/app/src/main/AndroidManifest.xml)
- Update `android:icon` and `android:roundIcon` to use `@drawable/ic_noti_logo`.

### UI: Settings & Profile

#### [MODIFY] [SettingsViewModel.kt](file:///C:/Users/Kamalesh/OneDrive/Documents/notify/notify/app/src/main/java/com/noti/app/ui/settings/SettingsViewModel.kt)
- Add `userName` and `userEmail` to `SettingsUiState`.
- Add functions to save name and email to `SharedPreferences`.

#### [MODIFY] [SettingsScreen.kt](file:///C:/Users/Kamalesh/OneDrive/Documents/notify/notify/app/src/main/java/com/noti/app/ui/settings/SettingsScreen.kt)
- Add a "Profile" section at the top of the screen.
- Include an avatar (using the new logo) and text fields for Name and Email.

## Verification Plan

### Automated Steps
- Build the project to ensure no resource or compilation errors.
- Verify that the new logo is correctly referenced in the manifest.

### Manual Verification
- Open the app and navigate to Settings.
- Verify the new Profile section is visible and functional.
- Restart the app and verify the profile data is persisted.
- Check the app launcher on the device/emulator to verify the new logo.
