# Implementation Plan: NOTI Pro Feature Suite

This ambitious plan adds 6 major features to transform NOTI into a comprehensive personal assistant.

## User Review Required

> [!CAUTION]
> **Permissions**: Location and Activity Recognition features require background permissions. You will see system prompts to "Allow all the time" for background location.
> **Privacy**: Semantic search and Smart Replies involve processing message content. This will be done locally whenever possible, but may use AI APIs if enabled.

## Proposed Changes

### Phase 1: Contextual Priority (Location & Activity)
- **Goal**: Make priority smart based on where you are.
- **Dependencies**: Add Google Play Services Location.
- **Logic**: Update `PersonalizedPriorityUseCase` to boost "Work" apps when at work coordinates and "Social" apps when at home.
- **Activity**: Auto-mute non-critical notifications while "Driving".

### Phase 2: Smart Notification Digests
- **Goal**: Bundle noise into scheduled reports.
- **UI**: Add "Digest Schedule" in Settings (e.g., 8 AM, 12 PM, 6 PM).
- **Logic**: Use `WorkManager` to collect LOW priority items and present them as a single "Digest" notification at the scheduled time.

### Phase 3: AI Smart Replies
- **Goal**: One-tap replies for messages.
- **Logic**: New `GenerateSmartRepliesUseCase`. The AI will suggest 3 short replies (e.g., "On my way", "I'll check later").
- **UI**: Add reply chips to the `NotificationCard` in the Inbox.

### Phase 4: Semantic Search
- **Goal**: Search by meaning, not just words.
- **Logic**: Improve the search filter to include related concepts (e.g., searching "Money" finds notifications about "Banks", "Bills", and "Payments").

### Phase 5: Calendar Integration
- **Goal**: Tasks to Calendar with one tap.
- **UI**: Add "Add to Calendar" button on `TaskCard`.
- **Logic**: Use Android `CalendarContract` to open the system calendar with pre-filled event details from the extracted task.

### Phase 6: Home Screen Widgets
- **Goal**: Productivity at a glance.
- **Feature**: Implement a "Critical Tasks" widget showing the top 3 items you need to act on immediately.

## Verification Plan

### Manual Verification
1. **Location**: Travel to a "Work" zone and verify Slack priority increases.
2. **Digest**: Set a digest for 1 minute from now, receive 3 low-priority pings, and verify they only appear at the scheduled time.
3. **Reply**: Receive a WhatsApp demo message and verify AI suggests relevant replies.
4. **Calendar**: Tap "Add to Calendar" on a task and verify the Calendar app opens with correct title/description.
