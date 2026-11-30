# EliteTeams v1.6.0

Your team chat becomes a real group messenger: your own messages sit on the left and everything you receive - teammates and the system - arrives from the right, each bubble ending in a classic curved messenger tail that sweeps down toward the sender's face. System announcements keep everyone posted, message levels reward active chatters with real Minecraft item badges, and you can finally reply to any message. Clicking a member opens a drawer with everything an owner needs: profile, permissions, kick and mute.

## New Features

- Messenger layout: the messages you send anchor on the left with your face at the edge, and every received message (from teammates or the system) anchors on the right. Own bubbles carry a light team-color tint so sides are always obvious.
- System messages: the system talks in the group like a member without a profile - just a bubble from the right with a purple "System" label above it. It announces when a member joins, leaves, is kicked (and by whom), comes online, and when someone unlocks a new chat level.
- Message levels: reach 10, 25, 50, 75, 100, 150 or 200 messages in your team to unlock Beginner, Engaged, Chat Master, Elite, Champion, Expert and King of Chat. Each level has its own color and a real Minecraft item badge - brick, iron ingot, gold ingot, diamond, emerald, netherite ingot and the nether star. The system congratulates you in the group and sends you a personal notification; your current level shows on the member profile.
- Reply to messages: every received bubble has a small curved reply arrow in its bottom-right corner. Press it to open the reply bar above the input ("Replying to ..." with an X to cancel), and your reply shows a clickable preview above its bubble - anyone pressing it jumps straight to the original message, which flashes briefly.
- Member drawer: click any member card in the members list and four separate action tiles slide out next to it - Profile (everyone), Permissions (owner only), Kick (owner only) and Mute (owner only). Muted members cannot send messages in the team until unmuted.
- Member profile view: shows the member's face with their name beside it, their rank, live lifetime playtime, total jumps, messages sent in the team and their current chat level with its item badge.
- The classic Minecraft font is now the one and only font of every EliteTeams menu (the old font switch option is gone). Arabic chat keeps its smooth connected rendering.

## Improvements

- Chat bubble tails are true classic messenger tails now: an asymmetric wedge that grows out of the bubble edge high above the middle, curls down toward the sender's face and ends in a point, with a concave underside carved by the same shader that draws the bubble - one continuous seamless piece, never an arrowhead.
- Member cards now outline the face in the member's rank color (gold for the owner, gray for members), and a small mute icon appears on muted members.
- The Settings and Invite buttons of the members list now use real Minecraft item sprites: the glow ink sac for Settings and the book and quill for Invite.
- Muted players see it directly: the chat input shows "You are muted in this team" instead of the normal hint.
- The permissions menu opened from the member drawer is intentionally empty for now - the full rank and permission system is on the way.

## Fixes

- Message bubbles and their tails never double-blend or show a seam anymore, whatever the window size.
- Team announcements are stored in the exact order they happened, so reopening the team chat shows the same history for everyone.
