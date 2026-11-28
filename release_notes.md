# EliteTeams v1.3.0

A big interface and team-system update: responsive menus, an Arabic-capable chat, a members sidebar with lifetime stats, and safer team ownership.

## New Features

- All menus are now responsive: panels, text and icons automatically adapt to the window size and GUI scale. Large screens get a slightly bigger menu, small screens shrink it, and the menu is never cut in half anymore.
- The main menu is now a wide panel: the CreateTeam and JoinTeam cards sit side by side instead of stacked.
- New hover animations for the two main cards: the card smoothly grows a little, its border turns orange (CreateTeam) or sky blue (JoinTeam), a soft 20% color tint fills the card under the text and icon, and a diagonal glass gleam repeatedly sweeps across it.
- Arabic text support in all mod menus: a bundled Arabic font (Noto Sans Arabic) with correct letter joining and right-to-left layout, exactly like the modern text system used for English. Arabic team-chat messages now render correctly.
- New team members sidebar in the team screen: every member shows a framed square skin face, a small green (online) or gray (offline) dot, the member name with the rank color, the total hours played on the server, and the total lifetime jump count.
- New Profile button in the sidebar (opens the member profile - customization coming soon) and a Settings button for the team owner only.
- Team settings screen (owner only): rename the team, change its color, and switch it between public and private.
- Leave confirmation dialog: the owner is warned that ownership will be transferred to the most active member, or that the team will be deleted when they are the last member.
- When the owner leaves, ownership is now transferred to the member with the most playtime. If no members remain, the team is deleted completely, including its saved messages.
- New server config file config/EliteTeams/service_config.json with a maxTeamMembers option (default 4). Full teams reject join requests, invites and instant joins.
- New members count in lists: teams show n/max members, and full teams display a red Full badge.

## Improvements

- Chat message bubbles now fit their content: short messages get a small bubble, longer messages wrap to multiple lines and the bubble grows with them.
- Skin faces are now framed squares with rounded corners showing the full face at a natural zoom level (previously a zoomed circle).
- Long typed messages now scroll inside the message box instead of overflowing outside it.
- Team chat history is saved in its own file (teams_messages.json) with a 50-message limit per team: the oldest message is dropped when a new one arrives. teams.json is now organized and clean.
- Lifetime player stats (playtime and jumps) are saved to player_stats.json every 5 minutes, on logout and on server shutdown.

## Fixes

- Fixed skin faces appearing zoomed like under a microscope (a rounding bug in the round texture shader).
- Fixed long text drawing outside the message input box.
