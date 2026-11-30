# EliteTeams

A competitive team management mod for **Minecraft 1.21.1** running on **NeoForge**.

Create and manage player teams through commands or a GUI, invite players with clickable invitations, and keep your squad organized.

## Commands

| Command | Description |
| --- | --- |
| `/EliteTeams` | Opens the EliteTeams menu |
| `/EliteTeams create` | Opens the menu on the team creation screen |
| `/EliteTeams create <name>` | Creates a team directly with the given name |
| `/EliteTeams invite <player>` | Invites a player to your team (player names are suggested) |
| `/EliteTeams join` | Joins the team of your latest pending invitation |
| `/EliteTeams leave` | Leaves your current team |
| `/EliteTeams info` | Shows your current team |

## Features

- Two ways to open the team menu: the commands above, or the **Teams** button inside your inventory.
- Large black menu panel with neatly arranged buttons.
- Team creation with an in-game name field.
- The invite screen lists all online players as clickable buttons.
- Clickable chat invitations: invited players click once to join instantly.
- Teams are saved automatically per world in `world/eliteteams/teams.json`.

## Installation

1. Install [NeoForge](https://neoforged.net/) 21.1.x for Minecraft 1.21.1 on your client and server.
2. Put the `EliteTeams-1.21.1-x.y.z.jar` file into the `mods` folder.
3. The mod must be installed on both client and server.

## Building from source

```bash
./gradlew build
```

The jar is generated in `build/libs/`.
