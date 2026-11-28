# EliteTeams v1.4.1

New team options (friendly-fire protection and join-request lock), a GUI invite screen, lifetime stats that now tick live for every player, and a lighter main menu - all wrapped in the classic rounded theme you know.

## New Features

- New CreateTeam options screen: the team name field comes first, then a "ColorName: Red" picker (click it to open all 20 colors - the selected color name is written in its own color), the Public Team switch, a new "Disable PVP" switch (on by default: members of the same team cannot hurt each other, melee or projectiles) and a new "Lock Requests" switch (off by default: players cannot send join requests to the team; the owner can still invite). Every option has its own professional icon.
- New Invite button in the members panel navigation: opens a screen with every online player (your own teammates excluded) - click a player to send them a join invitation. The clickable chat invitation is sent to them.
- The team settings screen (owner only) now also has the ColorName picker, the Disable PVP switch and the Lock Requests switch.
- Team name, type and member count now sit in the top-left corner of the team screen.
- Your own lifetime stats (playtime and jumps) are now shown on the main menu and on your profile screen, even when you are not in a team.

## Improvements

- Every menu keeps the classic rounded theme: the same soft rounded frames, colors and design as before.
- The main menu is now a light floating screen: the two action cards are much smaller with a tight gap, sit directly on a slightly dimmed screen, and keep all hover animations (smooth grow, colored border, tint and gleam).
- The members panel redesign: every member has their own card, the skin face is twice as big (framed square), the name with the rank in parentheses sits on the first line and the playtime and jump count sit directly under it.
- The bottom navigation of the members panel was redesigned: three compact buttons (Profile with your face, Settings, Invite) that stay inside the panel.
- Playtime counters now tick live on screen instead of freezing until the next menu refresh.
- The playtime and jump statistics of every member refresh instantly when someone logs in or out.
- The team join list shows a "Locked" badge for teams that stopped accepting join requests.

## Fixes

- Fixed skin faces rendering upside down.
- Fixed the members panel background crossing the separator line between the two sections.
- Fixed the hover gleam of the main cards leaking outside the card frame at its ends.
- Fixed the playtime counter appearing to reset or freeze: it now counts correctly for every player from the first minute they join the server.
