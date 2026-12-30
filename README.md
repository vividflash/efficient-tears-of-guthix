# Efficient Tears of Guthix

Feeling inefficient at collecting tears?\
This plugin highlights the most efficient spot(s).

It tells you when to enter, which wall to click and when to move to the next one.

It works on worlds where three streams of one colour come right after each other.
Pick a world with the green streams first (`GGGBBB`), blue first (`BBBGGG`) works
too.

To find a good world, hop or use a world helper like the Tears of Guthix
Crowdsourcing [plugin](https://runelite.net/plugin-hub/show/tog-crowdsourcing) or
[website](https://togcrowdsourcing.com/).

## Features

**Before the run**

- Tells you at login when your tears are ready to collect.
- Shows the order of the green and blue streams at Juna, so you know if this is
  a good world.
- Tells you when to enter, and stops you if you try to enter at a bad time.
- Shows which skill will get the XP, and when you can collect tears again.

**During the run**

- Marks the best wall and the second best wall, with the tile in front of them,
  and shows when you should stay where you are.
- Shows how many ticks are left until your blue stream moves. Colours and small
  squares show if it is the first, second or last blue stream.
- Marks the walls where the next blue stream can appear.
- Left click on a green wall only walks, so you don't lose tears by accident.
- Shows the tears you win or lose, and how much time you have left.

**After the run**

- Tells you in chat how many tears and how much XP you got, and how many tears
  a perfect run would give.

## Settings

**General**

- **Reaction speed**: ticks you take to click, `0` or `1`. At `1`, the move off
  the last blue stream shows a tick earlier. Default `0`.
- **Deprioritise green walls**: left click walks instead. Default `on`.
- **Deprioritise Juna**: left click walks until the stream order is supported.
  Default `on`.
- **Block entry unless correct timing**: stops you at Juna until the timing says
  `now`. Needs **Info panel** on. Default `on`.
- **BBBGGG Worlds**: `Allow` or `Block`. `Block` stops you at Juna. Default
  `Allow`.

**Walls & Tiles**

- **Wall**: marks the best wall in **Best wall colour**, and keeps it marked
  while you stand on it. Default `on`.
- **Wall style**: how a wall with a stream is marked. `Outline` of the stream,
  or `Hull` of the stream filled in. Default `Outline`.
- **Tile**: marks the tile in front of those walls. Default `on`.
- **Second best**: the next best wall in **Second best colour**, while you
  are not at the best wall. Default `on`.
- **Mark possible walls**: where the next blue stream can land, in
  **Possible wall colour**. Needs **Wall** or **Tile** on. Default `on`.
- **Mark bad walls**: walls to avoid while the streams move, in **Bad wall
  colour**. `None` or `Movement`. Default `None`.
- **Stream countdown**: ticks until your blue stream moves. Default `on`.
- **Countdown colours**: `Plain` is white, orange at 3 ticks or fewer.
  `Heat` is green, yellow and red for the first, second and last blue stream,
  `Colour blind` is white, yellow and magenta. Default `Heat`.
- **Countdown pips**: squares under the countdown, 3 filled on the first blue
  stream, 2 on the second, 1 on the last. Default `on`.
- **Dry wall countdown**: ticks left to wait at a dry wall. Default `off`.

**Info Panel**

- **Info panel**: stream order and when to enter. The settings below need it.
  Default `on`.
- **Hide order past Juna**: the info panel shows the stream order only at
  Juna. Default `on`.
- **Separate timer box**: own box for the entry timing and ticks left. Default
  `off`.
- **Ticks left**: ticks left in your run. Default `off`.
- **XP skill**: skill that gets the XP. Default `on`.
- **Refresh XP skill**: updates after each XP gain in the cave. Default `off`.
- **Next run**: time, quest points and XP until your next run, counted from the
  last run the plugin saw. Default `on`.

**Interface**

- **Tear change**: tears gained or lost, beside the tear counter. Default
  `on`.
- **Ticks left above bar**: ticks left in your run, above the time bar. Default
  `on`.
- **Ticks left follows bar**: centred above the remaining bar. Default `off`.
- **Login reminder**: chat message when a run is open, with the XP skill.
  Default `on`.
- **Run summary**: chat message with your tears, XP and the perfect run result
  at reaction speed `0` and `1`. Default `on`.
