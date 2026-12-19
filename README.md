<p align="center">
  <img src=".github/icon.png" alt="RexHolograms logo" width="128">
</p>

# RexHolograms

Holograms for Paper, Purpur, and Folia, built on display entities. Text lines use MiniMessage, show PlaceholderAPI values per player, and can animate. Item and block lines can spin. Every hologram is saved in `holograms.yml` and edited in game with `/holo`.

<p>
  <img src="https://img.shields.io/badge/Minecraft-1.21%2B-62B47A?style=for-the-badge" alt="Minecraft 1.21+">
  <img src="https://img.shields.io/badge/Java-21-blue?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21">
</p>

## Features

- Text, item, and block lines, plus `#SPACE` gaps, stacked from the top down
- MiniMessage text, with legacy `&` codes, `&#RRGGBB`, and `#RRGGBB` also accepted
- PlaceholderAPI placeholders and `{player}` show each player their own values, refreshed on a per-hologram interval
- Animations from `config.yml` with `{anim:<id>}`, and `{wave}` for moving gradients
- Spinning and glowing item and block lines, custom model data on items
- View distance, billboard, background colour, shadow, see-through, alignment, scale, line spacing, and line width per hologram
- Optional view permission per hologram
- Holograms only live while their chunk is loaded and are never written into the world save
- Folia support: every hologram is updated on the region that owns it

## Requirements

- Java 21
- Paper, Purpur, or Folia 1.21+
- PlaceholderAPI, if you want placeholders

## Install

1. Put the jar in `plugins/`
2. Restart
3. Stand where you want it and run `/holo create welcome <gold>Welcome!`

## Commands

| Command | Permission |
|---|---|
| `/holo help` | everyone |
| `/holo create <name> [text]` | `rexholograms.edit` |
| `/holo delete <name>` | `rexholograms.edit` |
| `/holo addline <name> <text>` | `rexholograms.edit` |
| `/holo setline <name> <line> <text>` | `rexholograms.edit` |
| `/holo insertline <name> <line> <text>` | `rexholograms.edit` |
| `/holo removeline <name> <line>` | `rexholograms.edit` |
| `/holo additem <name> <material\|hand> [spin] [glow] [cmd=<n>] [scale=<n>]` | `rexholograms.edit` |
| `/holo addblock <name> <material> [spin] [glow] [scale=<n>]` | `rexholograms.edit` |
| `/holo movehere <name>` | `rexholograms.edit` |
| `/holo move <name> <x> <y> <z> [world]` | `rexholograms.edit` |
| `/holo nudge <name> <x> <y> <z>` | `rexholograms.edit` |
| `/holo set <name> <option> <value>` | `rexholograms.edit` |
| `/holo clone <name> <new name>` | `rexholograms.edit` |
| `/holo rename <name> <new name>` | `rexholograms.edit` |
| `/holo list [page]` | `rexholograms.list` |
| `/holo near [radius]` | `rexholograms.list` |
| `/holo info <name>` | `rexholograms.list` |
| `/holo tp <name>` | `rexholograms.teleport` |
| `/holo reload` | `rexholograms.reload` |

Aliases: `/rexholograms`, `/hologram`, `/holograms`, `/rholo`. `rexholograms.admin` gives every permission and is the default for operators.

## Lines

```yaml
lines:
  - "<gradient:#7f5af0:#2cb1bc:{wave}><bold>My Server</bold></gradient>"
  - "<gray>Welcome, <white>{player}"
  - "<gray>Online: <white>%server_online%"
  - "<green>Loading{anim:dots}"
  - "#ITEM: DIAMOND_SWORD spin glow"
  - "#SPACE: 0.2"
  - "#BLOCK: GRASS_BLOCK spin scale=0.5"
```

## Documentation

The pages in [docs/](docs/index.md) drop into a Starlight site at `src/content/docs/rexholograms/`. Paste `docs/sidebar.mjs` into the site sidebar.

## License

Licensed under the [GNU Affero General Public License v3.0](LICENSE).
