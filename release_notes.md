# EliteTeams v1.7.0

The Vanilla look becomes the main theme of the mod: five more menus get the full classic Minecraft rebuild, one click sound rules them all, and system messages now stand apart.

## Changes

- Picking the Vanilla design in your personal profile now rebuilds five more menus in the classic pixel style, while picking any other design keeps them modern: the personal profile (stone window with a wood header, square pixel face, stats in a sunken plate and the three experimental pickers as pixel cells - the sound grid, the chat theme row and the avatar frame previews, each design drawn as a pixel frame in your rank color), the team settings (sunken name field with a gold frame while typing, a stone color row opening a dropdown of the twenty team colors, three pixel switches and a green Save button with a pixel check), the leave-team warning (red-titled wood header, warning lines with the heir in gold and the deletion warning in red, a red Leave and a stone Cancel button), the member profile (square pixel face with presence square, rank-colored stats list and the chat level line) and the member permissions panel (sunken rank row with a pixel chevron, a stone rank drawer with the current rank framed in gold, and seven pixel switches).
- Every menu keeps working exactly the same in both looks - the same fields, the same saves, the same permission gates, the same animations.
- New universal click sound: every button of the mod now plays the short Tick sound when pressed - the modern buttons, the pixel buttons, every switch, the nav buttons, the team cards, the filter pills and the color rows - instead of the plain Minecraft UI click. Menus that carry their own opening chime keep it on top of the tick.
- System messages (team announcements) now read apart from member messages: their background carries a slight violet tint and their "System" label is purple, in every chat design.
- New PixelToggleButton widget of the classic design: a chunky square switch in a sunken groove that turns green when on, snapping instantly between its two ends.

# EliteTeams v1.6.10

The Vanilla chat look gets its first polish pass: six small precision fixes, all inside the classic pixel design.

## Changes

- The Profile / Settings / Invite buttons of the players list now keep exactly the same frame whether you may press them or not: a disabled button keeps the same one-pixel border, raised 3D bevel, body and icon spot as the enabled one and only mutes its colors, so the three always read as precisely the same size in both states.
- The item icons of those buttons (and of the member drawer rows) lost their dark rounded backing square: the glow ink sac, the book and quill and the drawer items now float as bare sprites in both states.
- Every chat message row - the sender's face, the name, the text and the message background together - now keeps clear of the chunky scrollbar groove hugging the right edge of the conversation, so the scroll level marker never covers a face or a plate on your own messages anymore.
- The message backgrounds now carry pixel-rounded corners: a two-step pixel staircase cut on every corner, simple and tidy hard squares instead of smooth arcs, and the golden jump-flash border follows the same rounded silhouette.
- The reply arrow of a received message was redrawn as a precise single-stroke reply glyph - a left-pointing arrow whose tail hooks down at its right end - with its hit zone matching the real ink.
- The chat avatars are true squares now: the face blit, the fallback square and the frame all snap to the same integer square, so a fractional layout can never leave a one-pixel rectangle drift again.
- The rank item sits tight against the closing bracket - no gap between the item and the parenthesis anywhere ranks appear (the players list, the chat, the profiles, the permissions menu) - and it dips slightly below the text baseline so its optical center lines up with the rank name instead of floating above it.

# EliteTeams v1.6.9

The team chat gets a second face: a full classic Minecraft look you can switch on from your personal profile.

## Changes

- New "Vanilla" style in the Chat Theme section of the personal profile: the whole team chat screen - the window, the players list, the conversation, the buttons, the message box and every floating part of that screen - is rebuilt as a classic Minecraft GUI. Stone panels and a dark-wood header bar with hard pixel borders and 3D bevels, a golden team crown next to the team name, square message plates with square pixel skin faces, chunky square scrollbars, a green send button and text with the classic one-pixel drop shadow. No rounded corners, no gradients and no glow anywhere.
- Picking any of the other designs (Modern, Aurora, Carbon, Royal) turns the new look off and brings back the familiar messenger style instantly - the switch is a local preference of your own game.
- Every feature of the chat keeps working exactly the same in the new look: replies with their jump-to-message flash, the command suggestions, the member drawer, the colored system announcements, the Top leaderboard, the smooth scrolling and the live member stats.

# EliteTeams v1.6.8

The team browser got a full rebuild: finding the right team is now a search, not a scroll.

## Changes

- The Join Team screen is a whole new design. Every team is now a large card carrying its own color: a colored side stripe, a round badge with the team's first letter, the team name in its color, a small bar showing how full the team is (with the member count next to it) and a clear Public / Private / Full / Locked pill.
- New search box: type part of a team's name and the list narrows down instantly. The box keeps what you typed while the list refreshes.
- New All / Public / Private filter pills above the list, each showing how many teams fall in it. Teams you can actually join are sorted to the top; full and locked teams sink to the bottom of the list.
- Hovering an open team now tells you what the click does before you do it: the card lifts, glows in the team's color and a "Join" or "Request" hint slides in. Private teams say Request, public teams say Join. Full and locked teams stay dimmed and quiet.
- The list opens with a soft staggered entrance and every team's fill bar grows into place. The screen also plays the menu chime when it opens, like the other menus.
- Empty list? Two friendly states instead of one bare line: a "No teams yet" view with a Create Team button, and a "No teams match your filters" view with a Clear Filters button.
- The header shows a live count of all teams and their open spots, and the Esc key now behaves like the Back button instead of closing the menu entirely.

## Fixes

- Long team names no longer overlap the member count on the right: they shorten with "..." first, always leaving room for the status pill.

# EliteTeams v1.6.7

Three brand-new looks for your team chat, a rank item that moved inside its brackets, and a menu sound you can finally pick yourself.

## Changes

- The rank item now sits INSIDE the brackets next to the rank name, so a member card or chat bubble now reads like "Taha (Elite [diamond])" instead of showing the item outside. The change applies everywhere the rank appears: the players list, the chat bubbles, the profiles and the permissions menu.
- Menus with their own sound no longer also play the plain Minecraft button click on top of it: the two sounds never stack anymore. Buttons without a custom sound keep the normal click exactly as before.
- New in the personal profile: a "UI Sound Preview" section with ten candidate menu sounds - the current chime plus nine new ones (Soft Pop, Wood Tap, Bubble, Bell, Descend, Arpeggio, Tick, Glass Ping and Swipe). Click any of them to hear it; the one playing is marked with a little animated equalizer. This section is a temporary experiment: once the best sound is picked, the list will go away.
- New in the personal profile: a "Chat Theme" section that completely restyles the team chat screen - the window, the players list, the conversation, the buttons, the message box, the popups and every small detail. Three new designs are available next to the current one: Aurora (a deep indigo glass look with wide soft shapes and a glowing edge around your own bubbles), Carbon (a sharp near-black terminal look with green highlights and a full-width accent line under the header) and Royal (a warm dark brown and gold look with cream text and a golden glow around your own bubbles). The choice is saved on your own game, so every player can use their favorite.
