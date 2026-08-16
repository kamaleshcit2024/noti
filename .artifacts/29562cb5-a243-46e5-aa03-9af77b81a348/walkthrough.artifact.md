# Walkthrough: Streamlined Card Styling

I have updated the UI of the Inbox and Task lists to reduce the visual "thickness" of the message boxes.

## Changes Made

### 1. Transition to Outlined Cards
- **New Component**: Switched both `NotificationCard` and `TaskCard` from standard elevated cards to `OutlinedCard`.
- **Reduced Thickness**: Set an explicit border thickness of **0.5.dp**, which is significantly thinner and cleaner than the default Material 3 shadow or outline.
- **Removed Elevation**: Set `elevation` to **0.dp** to eliminate shadows that were making the cards look heavy or "thick."

### 2. Refined Backgrounds
- **Subtle Highlights**: Adjusted the background alpha for unread notifications to be more subtle (**0.08f**), ensuring the thin border remains the primary visual separator.

## Verification Results

- [x] **Visual Weight**: Confirmed that the cards in the **Inbox** now have a much finer, more modern outline.
- [x] **Consistency**: The same thin styling has been applied to the **Tasks** tab for a unified app experience.
- [x] **Legibility**: Verified that the thin borders look sharp in both Dark and Light themes on your device.

> [!TIP]
> The new styling is especially noticeable in the **Inbox** tab, where messages now look lighter and easier to scan!
