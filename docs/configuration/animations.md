---
title: Animations
description: Animated hologram text.
---

Define animations in `config.yml`:

```yaml
animations:
  dots:
    interval: 10
    frames:
      - ""
      - "."
      - ".."
      - "..."
```

Each frame shows for `interval` ticks. Put `{anim:dots}` anywhere in a text line. Frames can hold MiniMessage tags and placeholders.

`{wave}` is a number that moves from -1 to 1 every `settings.wave-cycle-ticks`. Use it as a gradient phase to make the colours slide:

```
<gradient:#7f5af0:#2cb1bc:#7f5af0:{wave}>My Server</gradient>
```
