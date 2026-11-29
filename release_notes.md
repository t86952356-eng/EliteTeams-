# EliteTeams v1.5.0

Messenger-style chat bubbles, a leave warning that floats over your team chat, smooth dropdowns, a playtime counter that can no longer be lost, and a new server option to disable team creation.

## New Features

- Chat messages are now real messenger bubbles (like Telegram): the sender's framed face sits left, a small tail points from the bubble to the face, and the sender name with the rank in parentheses plus the message text live inside the bubble. The name font is a little smaller than the message font.
- The leave-team warning is now a small dialog floating above your team chat: the chat stays visible behind a dimmed background, and the dialog smoothly scales and fades in when opened and out when you leave or cancel.
- New server option "allowTeamCreation" in config/EliteTeams/service_config.json (true by default). When set to false nobody can create a team - the CreateTeam card on the main menu is greyed out and the server rejects every attempt, GUI or command.
- The main menu now floats directly above the inventory when you open it with the "Teams" button in your inventory - the inventory stays visible behind the same compact menu design.

## Improvements

- The ColorName option no longer uses a full rectangle: the selected color name now sits in a small rounded chip drawn around the name only, written in its own color.
- The color dropdown is fully fixed: everything scales correctly with the window size, and no click can reach through the open dropdown anymore - a click either picks a color or closes the list (Esc closes it too).
- Team option switches are now toggled only by clicking the switch itself, not the whole row, and the switch is a little smaller.
- The members section of the team screen now has a lighter background than the chat section, so the two are clearly distinct.
- The two action cards of the main menu are smaller again, keeping all hover animations.

## Fixes

- Fixed player faces not rendering correctly: faces are now drawn exactly like the vanilla player list, always upright and undistorted.
- Fixed the lifetime playtime counter resetting when leaving the world: sessions are now tracked independently of server events, folded into the saved totals every 30 seconds and on every menu open, so playtime and jumps survive leaving, rejoining or even a crash.
