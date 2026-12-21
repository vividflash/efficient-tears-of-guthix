# Efficient Tears of Guthix

Feeling inefficient at collecting tears?\
This plugin highlights the most efficient spot(s) to pick in Tears of Guthix.

## Features

Works on `GGGBBB` and `BBBGGG` worlds.

**General**

- **Reaction speed**: ticks you take to click, `0` or `1`. At `1`, the last
  blue stream of a burst shows the first blue wall a tick earlier and keeps it.
  Default `0`.
- **Deprioritise green walls**: left click on a green wall walks. Default
  `on`.
- **Deprioritise Juna**: until the stream order is synced and supported,
  left click on Juna walks. Default `on`.
- **Block entry unless correct timing**: stops you at Juna until the order is
  supported and the timing says `now`. Needs **Info panel** on. Default `on`.
- **BBBGGG Worlds**: `Allow` or `Block`. `Block` stops you at Juna on these
  worlds and until the order is known. Default `Allow`.

**Walls & Tiles**

- **Wall**: marks the best wall in **Best wall colour**, and keeps it marked
  while you stand on it. Default `on`.
- **Wall style**: how a wall with a stream is marked. `Outline` of the stream,
  or `Hull` of the stream filled in. Default `Outline`.
- **Tile**: marks the tile to stand on in front of those walls. Default `on`.
- **Second best**: the next best wall in **Second best colour**, while you
  are not at the best wall. Default `on`.
- **Mark possible walls**: walls the next blue stream can land on, in
  **Possible wall colour**. Needs **Wall** or **Tile** on. Default `on`.
- **Mark bad walls**: walls to avoid while the streams move, in **Bad wall
  colour**. `None` or `Movement`. Default `None`.
- **Stream countdown**: ticks until your wall's blue stream moves. Default
  `on`.
- **Countdown colours**: `Plain` is white, orange at 3 ticks or fewer.
  `Heat` is green, yellow and red for the first, second and last blue stream,
  `Colour blind` is white, yellow and magenta. Default `Heat`.
- **Countdown pips**: 3 squares under the countdown on the first blue stream, 2
  on the second, 1 on the last. Default `on`.
- **Dry wall countdown**: ticks until the wait at a dry wall ends. Default
  `off`.

**Info Panel**

- **Info panel**: stream order, and at Juna when to enter. The settings below
  need it. Default `on`.
- **Hide order past Juna**: the info panel shows the stream order only at
  Juna. Default `on`.
- **Separate timer box**: moves the entry timing and ticks left to their own
  box. Default `off`.
- **Ticks left**: session ticks left, in the panel or the timer box. Default
  `off`.
- **XP skill**: at Juna, the skill that gets the XP. Default `on`.
- **Refresh XP skill**: picks the skill again after each XP gain in the cave.
  Default `off`.
- **Next run**: at Juna, time until the next run, counted from runs the plugin
  has seen, and the quest points or XP still needed. Default `on`.

**Interface**

- **Tear change**: tears gained or lost, beside the tear counter. Default
  `on`.
- **Ticks left above bar**: session ticks left, above the time bar. Default
  `on`.
- **Ticks left follows bar**: centred above the remaining bar, not the full
  bar. Default `off`.
- **Login reminder**: chat message with the XP skill when a run is open, going
  by the last run the plugin saw. Members worlds only. Default `off`.
- **Run summary**: chat message after the reward with the tears and XP
  gained, and the perfect run result at reaction speed `0` and `1`. Default
  `on`.
