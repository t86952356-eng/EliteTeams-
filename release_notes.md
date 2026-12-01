# EliteTeams v1.6.4

A detail pass on the team messenger: a redesigned message box, framed member avatars, colored system announcements and a smarter Top leaderboard with command suggestions.

## Changes

- The message box got its real design back: a light-black surface with a frame that glows orange only while you are writing and turns gray the moment you send the message (or click elsewhere). A rendering bug that painted the whole box orange when you clicked it was fixed at the root - outlines now hug shapes exactly at every corner, including sharp corners.
- Member avatars in the team members list are now real framed profile pictures: a decorative frame image with the player's skin face placed on top of it, shrunk so the frame's borders stay visible (the old rounded frame is gone).
- The members section navigation bar has its own visible footer color now, clearly distinct from its outline.
- System announcements are colored: the "online" word is green, "kicked" is red, "left" is gray and "joined" is sky blue, so the key fact of every announcement reads at a glance.
- The Top command leaderboard is vertical now - every rank sits on its own line - with the title reading "Top Message Ranking". The first name is red, the second orange-red, the third purple, and every later rank gray.
- Typing "/" in the message box (without sending) opens a simple command list above it: every team chat command with a short gray description, and clicking one types the full command into the box instantly. The Top command is listed with its explanation.
