# EliteTeams v1.6.3

A detail pass on the team messenger: borderless dialogs, an item-icon overlay fix, a new Top chat command and a cleaner header.

## Changes

- The leave-team warning, the member profile view and the member permissions menu lost their outline and their shadow completely: they are plain borderless panels floating over the blurred chat behind them.
- Fixed the member drawer's item icons (book, heavy core, barrier, ender pearl) staying visible on top of the menus opened above them: every stacked dialog (and the main menu over the inventory) now draws above the item renderer's z level, so the icons dim and blur properly behind menus like the rest of the screen behind them.
- The message box is the only field with sharp corners, and its transparent "Type a message..." hint now starts with a paper item drawn at the exact size of the font.
- The reply bar above the message box is dynamic: it grows with the sentence it quotes (up to the message box width) instead of always spanning the full width.
- Every Close button moved a little closer to the bottom edge of its panel and now carries the wooden door item as its icon.
- New team chat command: typing Top or /Top (in any case) makes the system publish the team's message leaderboard into the conversation (1. Name (N msgs), 2. ...).
- The chat header is cleaner: the team name stands alone in the top corner - the public/private status text and the duplicate lowercase member counter next to it are gone, and the uppercase MEMBERS n/max label under the name is the one counter that stays.
- The members section navigation bar is now a sharp-cornered outlined strip docked flush between the panel's left border and the section separator - no gaps, no rounded corners - and its three buttons fill it evenly.
- Disabled buttons (locked by rank or unavailable) no longer draw their white outline frame: they are simply dark and dimmed.
