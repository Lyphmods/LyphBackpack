# What is left to do

Short view. The details are in [ROADMAP.md](ROADMAP.md), the expected behaviour in [SPEC.md](SPEC.md). **Update at the end of every task.**

_Last updated: 2026-12-12._

## Priorities
1. **Crafting grid upgrade** (SPEC.md §16): smithing table, leather template; in progress.
2. **To decide (Lyphmeno)**: cost of the extra rows (easy materials), ender pocket's cost, whether upgrades can be taken off.
3. **Step 5**: LyphSleepingBag compat (ROADMAP.md). Its `api` jar comes through the Lyph Maven repository (handbook, ENGINEERING.md): LyphSleepingBag's CI must publish it there first (not there on 2026-12-11). The sleeping bag will take a slot in the specialized slots panel.

## To check in game (Lyphmeno)
- IN_GAME_TESTING.md, "Compass slot" and "The spyglass on the backpack" (2026-12-12), on both loaders.
- Validated on 2026-12-12 on Fabric: specialized slots panel; worn lantern light with LambDynamicLights.
- IN_GAME_TESTING.md, "Setup", steps 1 to 4 (step 4 especially on NeoForge) "Specialized slots" (zoom especially on NeoForge, sounds with two players, light with LambDynamicLights) and "Lantern on and off, and swinging" (direction of the swing), on both loaders.

## To decide (Lyphmeno)
- Gesture to sleep from the backpack (SPEC.md §5, proposed: N key): to settle before step 5.
- Upgrades: cost and way to apply them, outside the usual ores (ROADMAP.md, step 7); theme (amethyst?) and final visuals with the design.
- The mod's licence.

## Later
- Sorting and restocking, dyeing, backpack + elytra fusion (ROADMAP.md, "Later").
- Accessories compat as soon as it is out for 26.x.
- Port to Minecraft 26.4 as soon as NeoForge publishes it (DECISIONS.md).
