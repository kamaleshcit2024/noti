# Implementation Plan: Deduplicate Notifications in Inbox

The user reported that the app shows the same notification multiple times. This happens because `NotiListenerService` receives multiple events for the same notification (e.g., during updates or summary changes) and currently inserts a new record every time.

## User Review Required

> [!NOTE]
> **Deduplication Strategy**: I will implement content-based deduplication. If a notification arrives with the exact same Package Name, Title, and Text as an existing one, it will **update** the existing entry (refreshing the timestamp) instead of creating a duplicate. This ensures the Inbox stays clean while still showing the most recent activity.

## Proposed Changes

### Data Layer

#### [MODIFY] [NotificationEntity.kt](file:///C:/Users/Kamalesh/OneDrive/Documents/notify/notify/app/src/main/java/com/noti/app/data/local/entity/NotificationEntity.kt)
- Add a unique index on `packageName`, `title`, and `text` to the `@Entity` annotation.
- This allows the database to enforce uniqueness of the content.

#### [MODIFY] [NotificationDao.kt](file:///C:/Users/Kamalesh/OneDrive/Documents/notify/notify/app/src/main/java/com/noti/app/data/local/dao/NotificationDao.kt)
- Ensure the `insert` method uses `OnConflictStrategy.REPLACE`. (It already does, but the unique index will now trigger it for duplicates).

### Service Layer

#### [MODIFY] [NotiListenerService.kt](file:///C:/Users/Kamalesh/OneDrive/Documents/notify/notify/app/src/main/java/com/noti/app/service/NotiListenerService.kt)
- (Optional) Filter out common noisy notifications (like ongoing progress bars) if they don't have useful text.

## Verification Plan

### Automated Steps
- Build the app to verify the Room schema change (might require a migration or `fallbackToDestructiveMigration`).
- Since it's a new app, `fallbackToDestructiveMigration` is likely already enabled or acceptable.

### Manual Verification
- Send a test notification to the device.
- Update that notification (e.g., by sending the same message again or an app updating its own notification).
- Verify that only one entry exists in the "Inbox" and its timestamp reflects the latest update.
