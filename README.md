# LPHomes

Lightweight, GUI-based homes plugin. Simple, friendly, and easy to set up.

Set homes, teleport to them, and manage everything from a clean menu. No clutter, no complicated setup.

## Features

- **Configurable GUI** — customize the homes menu and delete confirmation screen (items, slots, lore, click actions)
- **Commands & menu** — `/sethome`, `/home`, `/delhome`, or just open `/homes`
- **Teleport delay** — optional countdown; moving cancels the teleport
- **Safe location check** — warns you if a home looks unsafe, with confirm to go anyway
- **Home limits** — control how many homes each player can have via permissions
- **Admin tools** — manage other players’ homes, reload configs
- **Custom messages** — edit every message in `messages.yml`
- **Database support** — MariaDB or SQLite
- **Folia support**

## Commands

| Command | Description |
|---------|-------------|
| `/sethome <name>` | Set a home |
| `/home <name>` | Teleport to a home |
| `/delhome <name>` | Delete a home |
| `/homes` | Open the homes GUI |
| `/homes manage <player>` | Manage another player’s homes |
| `/homes reload` | Reload config & GUI |
| `/homes confirm` | Confirm unsafe teleport |

## Requirements

- Paper 1.21+ (or Folia)
- Java 21

## License

MIT — see [LICENSE](LICENSE).
