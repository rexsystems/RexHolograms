---
title: Settings
description: config.yml for RexHolograms.
---

| Key | Default | What it does |
|---|---|---|
| `settings.animation-tick` | `2` | Ticks between hologram updates. Animations and spinning lines move at this rate |
| `settings.viewer-check-ticks` | `10` | Ticks between checks for nearby players |
| `settings.create-height` | `2.0` | Blocks above your feet for `/holo create`, `movehere`, and `clone` |
| `settings.default-line` | `<white>Hologram <gray>{name}` | First line when `/holo create` gets no text |
| `settings.wave-cycle-ticks` | `40` | Ticks for one full cycle of `{wave}` |
| `settings.max-lines` | `64` | Lines per hologram |
| `lines.item-scale` | `0.6` | Size of item lines without `scale=` |
| `lines.block-scale` | `0.45` | Size of block lines without `scale=` |
| `lines.spin-speed` | `4.0` | Degrees per tick for spinning lines |

`defaults` holds the values a new hologram starts with. Change one hologram with `/holo set`:

| Option | Values |
|---|---|
| `view-distance` | 4 to 512 blocks |
| `update-interval` | Ticks between placeholder updates |
| `billboard` | `center`, `fixed`, `vertical`, `horizontal` |
| `background` | `default`, `none`, `#RRGGBB`, `#AARRGGBB` |
| `shadow` | `true`, `false` |
| `see-through` | `true`, `false` |
| `alignment` | `left`, `center`, `right` |
| `scale` | 0.05 to 20 |
| `line-spacing` | Height of one text row before scale |
| `line-width` | Pixel width before text wraps |
| `permission` | A permission node, or `none` |

A reload that adds new keys writes `config.yml.bak.<timestamp>` first. Values you already set stay as they are.
