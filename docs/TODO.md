# What is left to do

Short view. The details are in [ROADMAP.md](ROADMAP.md), the expected behaviour in [SPEC.md](SPEC.md). **Update at the end of every task.**

_Last updated: 2026-12-13._

## Priorities
1. **Upgrades to check in game** (crafting grid, extra rows, ender pocket), then adjust costs with Lyphmeno; whether upgrades can be taken off; amethyst upgrade to define.
2. **Crafting grid**: recipe book (optional, DECISIONS.md 2026-12-12).
3. **Step 5**: LyphSleepingBag compat (ROADMAP.md). Its `api` jar comes through the Lyph Maven repository (handbook, ENGINEERING.md): LyphSleepingBag's CI must publish it there first (not there on 2026-12-11). The sleeping bag will take a slot in the specialized slots panel.

## To check in game (Lyphmeno)
- IN_GAME_TESTING.md, "Upgrades: the crafting grid", "Upgrades: extra rows and ender pocket", "Compass slot" (edge cases) and "The spyglass on the backpack" (2026-12-12), on both loaders.
- Validated on 2026-12-12 on Fabric: specialized slots panel; worn lantern light with LambDynamicLights; the compass slot works (basics).
- IN_GAME_TESTING.md, "Setup", steps 1 to 4 (step 4 especially on NeoForge) "Specialized slots" (zoom especially on NeoForge, sounds with two players, light with LambDynamicLights) and "Lantern on and off, and swinging" (direction of the swing), on both loaders.

## To decide (Lyphmeno)
- Gesture to sleep from the backpack (SPEC.md §5, proposed: N key): to settle before step 5.
- **Look of the backpack screen**: Lyphmeno wants to redo the vanilla inventory's look into something nicer, then fit the backpack screen to it (2026-12-13): to discuss before step 8.
- Upgrades: cost of the next ones, easy to get (ROADMAP.md, step 7); amethyst kept for a later upgrade; final visuals with the design.
- The mod's licence.

## Later
- Sorting and restocking, dyeing, backpack + elytra fusion (ROADMAP.md, "Later").
- Accessories compat as soon as it is out for 26.x.
- Port to Minecraft 26.4 as soon as NeoForge publishes it (DECISIONS.md).
