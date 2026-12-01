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
- **Block entry unless correct timing**: holds Juna's last dialogue until the
  timing says `now`, while the **Info panel** is on. Default `on`.
- **Allow BBBGGG worlds**: `off` counts `BBBGGG` worlds as not efficient.
  Default `on`.

**Walls & Tiles**

- **Wall**: marks the best wall in **Best wall colour**, and keeps it marked
  while you stand on it. Default `on`.
- **Wall style**: how a wall with a stream is marked. `Outline` of the stream,
  or `Hull` of the stream filled in. Default `Outline`.
- **Tile**: marks the tile to stand on in front of those walls. Default `on`.
- **Second best**: the next best wall in **Second best colour**, while you
  are not at the best wall. Default `on`.
- **Mark possible walls**: walls the next blue stream can land on, in
  **Possible wall colour**. Default `on`.
- **Mark bad walls**: walls you should not be at, in **Bad wall colour**.
  Default `off`.
- **Stream countdown**: ticks until your wall's blue stream moves. Default
  `on`.
- **Dry wall countdown**: in red, ticks until the wait at a dry wall ends.
  Default `off`.

**Interface**

- **Info panel**: stream order, session ticks left, and at Juna when to
  enter. Default `on`.
- **Hide order past Juna**: the info panel shows the stream order only at
  Juna. Default `on`.
- **Separate timer box**: entry timing and ticks left in their own box.
  Default `off`.
- **XP skill**: at Juna, the skill that gets the XP. Default `on`.
- **Refresh XP skill**: picks the skill again after each XP gain in the cave.
  Default `off`.
- **Tear change**: tears gained or lost, beside the tear counter. Default
  `on`.
- **Ticks left**: `Overlay` (info panel or timer box), `Interface` (above
  the time bar) or `Both`. Default `Interface`.
- **Ticks left follows bar**: centred above the remaining bar, not the full
  bar. Default `off`.
- **Login reminder**: chat message on login naming the skill that gets the XP
  while a run is open. Default `off`.
- **Next run**: at Juna, time until the next run, counted from runs the plugin
  has seen, and the quest points or XP still needed. Default `on`.
- **Run summary**: chat message after the reward with the tears and XP
  gained, and the perfect run result at reaction speed `0` and `1`. Default
  `on`.
