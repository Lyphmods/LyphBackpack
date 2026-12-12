# Roadmap

Each step ends with CI green on both loaders and an in-game check by Lyphmeno (IN_GAME_TESTING.md). Expected behaviour: [SPEC.md](SPEC.md).

## Done: 0. Setup
- [x] Multiloader repository (`common/`, `fabric/`, `neoforge/`), Minecraft 26.3
- [x] CI: one job per loader, a dedicated server started on each, commit-lint
- [x] Starter docs and specification
- [x] Answers to the specification's open questions
- [ ] In-game check: the mod loads on both loaders

## Done: 1. The backpack as an item (2026-12-09)
- [x] Item `lyph_backpack:backpack` (stack of 1), contents in the vanilla `minecraft:container` component
- [x] "What doesn't fit" rule (`BackpackStorage`, tag `lyph_backpack:not_storable`): no backpack in a backpack, neither through a Shulker box nor a bundle
- [x] Contents drop if the item on the ground is destroyed
- [x] Backpack screen (`BackpackMenu`, `BackpackScreen`, placeholder chest background), openable from step 2
- [x] Placeholder recipe, "Tools & Utilities" creative tab, placeholder texture
- No level nor GameTests at this step (DECISIONS.md, 2026-12-09)

## Done: 2. The placed backpack (2026-12-09)
- [x] Block `lyph_backpack:backpack` (oriented, waterloggable, small shape) and its block entity
- [x] Place while sneaking, open with several players, pick up while sneaking with an empty hand (into the inventory, onto the back at step 3)
- [x] Break, explode, push with a piston: a single item drops, with its contents (`copy_components` loot table); in creative too if it isn't empty
- [x] Hoppers (same rule as the screen) and comparators
- [x] Server GameTests (Fabric): place and pick up, plain right-click without placing, breaking, hoppers, destroyed item

## Done: 3. The worn backpack (2026-12-09)
- [x] Storage on the player through each loader's data attachments (`WornBackpackStorage`), appearance without contents synced to other players
- [x] Put on: right-click with the backpack in hand (swap with the backpack already worn); picking up a placed backpack puts it on the back if it is free
- [x] B key: open; sneak + B: take off (empty hand, otherwise inventory, otherwise ground)
- [x] Death without keepInventory: the backpack drops with its contents (on NeoForge through the death drops list, for grave mods); with keepInventory: kept
- [x] Worn backpack screen closed as soon as the backpack leaves the back (no duplication)
- [x] GameTests: put on and swap, open and save, take off and close the screen, death

## Done: 4. Rendering on the back (2026-12-09)
- [x] Player render layer (`BackpackLayer`): the placed backpack's model, stuck to the back, follows the body (sneaking, swimming)
- [x] One pixel further out with a chestplate; nothing on an invisible player; cape hidden
- [x] Without a mixin: layer and cape registered through both loaders' APIs
- [x] Screenshots in CI (`screenshots.yml`, Fabric client test): from behind, from the front, from the side, with a chestplate, sneaking, placed backpack

## Done: specialized slots (2026-12-11, SPEC.md §12 to §14)
- [x] LyphCore 0.1.0 embedded; zoom options in the Lyph menu
- [x] Slots: `lyph_backpack:attachments` component, panel to the right of the screen with ghost icons, worn and placed backpack, hoppers excluded, GameTests (5)
- [x] Zoom: hold C, wheel (×1.5 to ×20), sensitivity, smooth transition; maths in `core` (JUnit tests); camera mixin on both loaders, mouse and wheel through events (NeoForge) or mixins (Fabric); spyglass sounds heard by everyone
- [x] Lantern: hangs on the worn and placed backpack; real block light for the placed backpack; LambDynamicLights compat for the worn backpack
- [x] Screenshots (Fabric): lanterns, zoom

## Done: lantern on and off, and swinging (2026-12-11, SPEC.md §14)
- [x] Right-click on the lantern in the screen switches it off and on; component `lyph_backpack:lantern_unlit`; no light when off (placed, LambDynamicLights); putting a lantern in lights it; GameTest
- [x] Look: glowing when lit, darker when off, dimmed in its slot; sounds heard by everyone
- [x] Swinging pendulum on the worn backpack (`core.LanternSwing`, JUnit tests), sway with each step
- [x] Screenshots (Fabric): switched off by night and by day, walking

## Done: the spyglass on the backpack (2026-12-12, SPEC.md §13)
- [x] Spyglass strapped on the side of the worn and placed backpack; at the eye, arm raised, while zooming (third person and others); who zooms is synced (`zooming` attachment)
- [x] NeoForge: render state modifier; Fabric: `AvatarRendererMixin`
- [x] Screenshot (Fabric): `spyglass_at_the_eye`

## Next steps
1. **Step 5 — LyphSleepingBag compat** (API version 1, SPEC.md §5): dedicated slot (`isSleepingBag`), rendering on the backpack (`color`, hidden if `isInSleepingBag`), key to sleep (`trySleep`), `rollUp` if the backpack leaves the back or the sleeping bag leaves its slot during sleep, conditional recipe, optional dependency declared on both loaders.
   - **The `api` jar** comes through the Lyph Maven repository (`Lyphmods/maven`, handbook, 2026-12-10), like LyphCore, as soon as LyphSleepingBag publishes it there.
   - To check: a recipe with both loaders' conditions (`fabric:load_conditions` and `neoforge:conditions`) in the same JSON in `common/`.
2. **Step 6 — Slot mods** (`compat/`): Trinkets Updated (both loaders) and Curios (NeoForge); Accessories when it moves to 26.x.
3. **Step 7 — Upgrades** (SPEC.md §10, decisions of 2026-12-11 and 2026-12-12):
   - [x] **Compass slot** (2026-12-12, SPEC.md §15): tag `lyph_backpack:compasses`, third specialized slot, corner display (option: corner), switched off by right-click (`compass_off`), drawn on the front pocket; switchable slots generalized; GameTests (2), screenshots (Fabric). To check in game.
   - **How upgrades are applied** (decided 2026-12-12, SPEC.md §10): smithing table, leather template + backpack + material; tooltip lines like enchantments; permanent.
   - [x] **Upgrade system** (2026-12-12): leather template (`backpack_upgrade_template`), recipe type `lyph_backpack:backpack_upgrade` (refuses a backpack that already has the upgrade), one marker component per upgrade, tooltip lines; GameTests (2). To check in game.
   - [x] **Crafting grid** (2026-12-12, SPEC.md §16): smithing table with a crafting table; 3×3 grid and result in a panel left of the screen, emptied into the inventory on close, shift-click on the result; GameTests (3), screenshot `crafting_grid_in_the_backpack_screen` (Fabric). To check in game. Recipe book not there yet (DECISIONS.md).
   - [x] **Extra rows** (2026-12-12, SPEC.md §17): a chest per row, 27 → 63 slots (7 rows); upgrades get levels; one menu type per size; GameTest, screenshot `all_upgrades_seven_rows`. To check in game.
   - [x] **Ender pocket** (2026-12-12, SPEC.md §18): ender chest; button under the specialized slots opens the player's ender chest; GameTest. To check in game.
   - Costs of all upgrades provisional, to adjust after playing.
   - **Map slot** (liked, not decided): a small map view; a minimap is a big piece of work, to weigh.
4. **Step 8 — Final visuals** (design by Lyphmeno and his partner), including possibly a dedicated look for a switched-off lantern (DECISIONS.md, 2026-12-11).
5. **Step 9 — "Back" slot in the inventory screen**, without a slot mod (at the very end).

## Later (noted, not scheduled)
- **Sorting and restocking** (Lyphmeno, 2026-12-11): items picked up go straight into the backpack by filter; an emptied hotbar stack is refilled from the backpack. To be weighed against LyphSorting (handbook, BRAND.md).
- **Dyeing the backpack** (postponed, 2026-12-11: too much 3D work for now).
- Backpack + elytra fusion (Lyphmeno's idea, 2026-12-08).

## Technical debt
_(Nothing for now.)_
