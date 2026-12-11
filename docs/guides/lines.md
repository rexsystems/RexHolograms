---
title: Lines
description: The line types a hologram can have.
---

The first line sits at the hologram's location. The rest stack below it.

| Line | Example |
|---|---|
| Text | `<gold>Welcome, {player}` |
| Item | `#ITEM: DIAMOND_SWORD spin glow cmd=1001 scale=0.8` |
| Block | `#BLOCK: GRASS_BLOCK spin scale=0.5` |
| Gap | `#SPACE: 0.3` |

## Text

Text uses MiniMessage. `<newline>` starts a new row inside the same line. `{player}` is the viewer's name. PlaceholderAPI placeholders such as `%player_level%` are filled for each viewer.

A hologram with `{player}` or placeholders gives each nearby player their own copy, visible only to them, and refreshes it every `update-interval` ticks. Other holograms use one copy that everyone sees.

## Items and blocks

- `spin` turns the line around its centre
- `glow` adds the glowing outline
- `cmd=<n>` sets custom model data on an item
- `scale=<n>` sets the size

`/holo additem <name> hand` copies the material and custom model data of the item you hold.
