---
title: Commands
description: RexHolograms commands and aliases.
sidebar:
  order: 1
---

The command is `/rexholograms`. Aliases are `/holo`, `/hologram`, `/holograms`, and `/rholo`. Lines are numbered from 1.

| Command | What it does |
|---|---|
| `/holo create <name> [text]` | Creates a hologram above you |
| `/holo delete <name>` | Deletes it |
| `/holo list [page]` | Lists all holograms |
| `/holo near [radius]` | Lists holograms around you, 32 blocks by default |
| `/holo info <name>` | Shows options and raw lines |
| `/holo addline <name> <text>` | Adds a line at the bottom |
| `/holo setline <name> <line> <text>` | Replaces a line. Tab completes the current text |
| `/holo insertline <name> <line> <text>` | Inserts a line before that number |
| `/holo removeline <name> <line>` | Removes a line |
| `/holo additem <name> <material\|hand> [options]` | Adds an item line |
| `/holo addblock <name> <material> [options]` | Adds a block line |
| `/holo movehere <name>` | Moves it above you, facing you |
| `/holo move <name> <x> <y> <z> [world]` | Moves it. `~` works for players |
| `/holo nudge <name> <x> <y> <z>` | Moves it by an offset |
| `/holo set <name> <option> <value>` | Changes an option |
| `/holo clone <name> <new name>` | Copies it, above you when run by a player |
| `/holo rename <name> <new name>` | Renames it |
| `/holo tp <name>` | Teleports you below it |
| `/holo reload` | Reloads `config.yml` and `holograms.yml` |
