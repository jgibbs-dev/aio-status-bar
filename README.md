# AIO Status Bar

One thin bar sitting on top of the chatbox, so the info you check most is always in the same place:

| Group | Shows |
|---|---|
| **Bossing** | Boss icon, kills/hr, session kills and total kill count. Hover for average/fastest kill and session time. |
| **Farming** | One icon per tracked patch type / birdhouses / contract: green tick = ready, orange clock = growing (soonest first), red cross = not planted. Hover for time left. |
| **Boosts** | Boosted (green) / drained (red) skill levels. |
| **Spells** | Thrall, vengeance, death charge, mark of darkness, shadow veil, ward, corruption, vile vigour, magic imbue, charge: icon + timer while active, orange clock on cooldown, red cross + "Recast" when it runs out. |
| **Potions** | Divine, overload, stamina, antifire, antipoison/anti-venom, prayer regen, menaphite, goading, surge and heart timers. |
| **Other timers** | Gravestone (first on the combat row), cannon decay/repair, freezes, teleblock, staff of the dead, dragonfire shield, ToA supplies, smouldering heart/gland, prayer enhance. On the skilling row: pickpocket stun, spellbook swap, farmer's affinity, home/minigame teleport cooldowns. |

The bar follows the chatbox in fixed and resizable modes and hides when chat is collapsed or nothing is active.

## Farming data
Farming and birdhouse info is **read** from RuneLite's built-in **Time Tracking** plugin, which must be enabled
to record your patches. This plugin never writes to that data.

## Kills per hour
Kills are detected from the game's kill-count messages. For bosses where the game prints a duration, that time is used;
for others (GWD, DKs, wildy bosses, etc.) the fight is timed from your first hitsplat. A session ends when you kill a
different boss or after the configurable timeout. Kills/hr can be based on total session time (incl. banking) or kill time only.

## Credits
This plugin merges and re-implements ideas and code from:
- [Bossing Info](https://github.com/Mrnice98/BossingInfo) by MrNice98 (BSD-2) — boss list, kill-count strings, timeouts, detection approach.
- [Time Tracking Reminder](https://github.com/queicherius/runelite-time-tracking-reminder) by David Reess (BSD-2) —
  read-only copies of RuneLite's time tracking classes in `farming/runelite/` and the readiness logic.
- [Spell Reminder](https://github.com/PortAGuy/thrall-helper) by PortAGuy (BSD-2) — spell list and detection logic.
- [RuneLite](https://github.com/runelite/runelite) (BSD-2) — Time Tracking, Timers & Buffs and Boosts Information plugins.

## Development
```
./gradlew build   # compile + unit tests
./gradlew run     # launch a dev RuneLite client with the plugin loaded
```
`src/main/java/com/chatstatusbar/farming/runelite/` should be refreshed when RuneLite's time tracking code changes
(see `update.js` in the Time Tracking Reminder repo for how it is generated).
