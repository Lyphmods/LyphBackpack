# Decisions

One entry per decision: date, title, what is decided, why, what was rejected. What is decided here does not change without Lyphmeno's explicit agreement. Decisions shared by all mods are in Lyphmods/handbook.

## 2026-12-08 — Fabric + NeoForge, Minecraft 26.3, Java 25
Shared Lyph rule (handbook, ENGINEERING.md): two loaders from the start, multiloader layout (Fabric Loom, ModDevGradle), without Architectury.
Version: Lyphmeno wants the latest stable version. Minecraft 26.4 comes out on 2026-12-08, but NeoForge only publishes for 26.3 so far (26.3.0.119); Fabric API already follows 26.4. So we start on **26.3**, the latest stable version available on both loaders, and port to 26.4 as soon as NeoForge publishes it (PORTING.md).

## 2026-12-08 — Module layout
- `common/` compiles against vanilla Minecraft (NeoForm, official names: since 26.1 the game is no longer obfuscated); its sources are compiled into each loader's jar, it is never published on its own (model: jaredlll08/MultiLoader-Template, CC0).
- `core` is a **package** of `common`, not a module: the "pure Java" rule is checked by a test (`CoreIsolationTest`) rather than by Gradle, to keep three simple modules.
- The handbook's server/client split (`src/main` / `src/client`) becomes a split **by package** (`client/`): ModDevGradle doesn't split sources by environment. Nothing outside `client/` references a client class; the loaders only call `client/` from their client entry point.

## 2026-12-08 — Basic behaviour (Lyphmeno's request)
- Worn on the back, never in place of the chestplate. Without another mod, stored on the player, shown on the back, opened with a key. With a slot mod, in its "back" slot (isolated `compat/`). The "back" slot in the inventory screen comes at the very end.
- Placeable as a block, openable when placed.
- The size of a chest to start with; upgrades on a theme of their own, not iron, diamond, netherite.
- Sleeping bag: sleep anywhere, skip the night, without changing the respawn point.

## 2026-12-08 — Contents in the item, no backpack inside a backpack
The contents live in a data component of the item, like a Shulker box: it is the vanilla mechanism, it follows the item everywhere without a global registry. Refused items are those the game already refuses in a portable container (`canFitInsideContainerItems`: Shulker boxes, backpacks), plus a data tag for modpacks. Rejected: a unique id per backpack with contents stored in the world (more desync cases, useless here).

## 2026-12-08 — Lyphmeno's answers to the specification's questions
- **Gestures**: right-click in the air with the backpack in hand to put it on; sneak + B key to take it off; no opening from the hand or the inventory (the backpack opens worn or placed).
- **Death**: the worn backpack drops as an item, with its contents. Protecting the inventory on death will come from a future "basic" Lyph mod (grave), not this one.
- **Sleeping bag**: separate item, in 16 colours, rolled up on waking. Two backpack recipes (with and without). A dedicated slot in the backpack screen lets one be attached later or its colour changed.
- **Slot mods**: support all three (Accessories, Trinkets Updated, Curios), each in its `compat/`, as long as it stays simple; otherwise we go without, the worn backpack without a slot staying compatible with elytra. In 26.3: Trinkets Updated and Curios; Accessories when it moves to 26.x.
- Idea noted for later: backpack + elytra fusion.

## 2026-12-09 — The sleeping bag becomes a separate mod: LyphSleepingBag
The sleeping bag (item, colours, sleeping without a respawn point, rolling up) lives in its own standalone mod, `Lyphmods/LyphSleepingBag`. LyphBackpack depends on it **optionally**: if it is installed, a `compat/` package adds the dedicated slot in the backpack screen, the rendering on the backpack, the key to sleep (which delegates to LyphSleepingBag) and the "backpack with sleeping bag" recipe (conditional recipe); otherwise none of this exists.
Why: each mod makes sense alone ("basic" Lyph mods), LyphBackpack ships sooner, and the riskiest part is tested separately. LyphSleepingBag is coded first; the compat comes after, against its real API.
Accepted consequence: removing LyphSleepingBag from a world loses the sleeping bags attached to backpacks (Minecraft's normal behaviour when a mod is removed).

## 2026-12-09 — Integrating LyphSleepingBag through its API version 1
LyphSleepingBag is ready (steps 1 to 3, CI green on both loaders). LyphBackpack uses it **only** through its public API, `io.github.lyphmods.sleepingbag.api.SleepingBags` (`isSleepingBag`, `color`, `trySleep`, `isInSleepingBag`, `rollUp`, `SleepResult`), according to its docs/API.md:
- compiled against LyphSleepingBag's `api` jar as `compileOnly`, never included in our jar;
- **a single compat class** imports the API (`compat/sleepingbag/SleepingBagCompat`), loaded only after `isModLoaded("lyph_sleepingbag")` (Fabric) / `ModList.get().isLoaded("lyph_sleepingbag")` (NeoForge), the id written as a string;
- dependency declared optional: `suggests` (Fabric), `type = "optional"` (NeoForge).
The sleeping bag item stays in the backpack's slot during sleep (LyphSleepingBag's choice, "The item never leaves the inventory"): no logic to give it back on waking on our side. We call `rollUp` if, while the wearer sleeps, the backpack leaves the back or is placed, or if the sleeping bag leaves its slot. The roll is hidden on the backpack when `isInSleepingBag` is true.
No integration code before step 5.

## 2026-12-09 — Starting a server in CI
Taken from the handbook's template (which came from LyphSleepingBag): each CI job starts a dedicated server of its loader (`.github/smoke-server.sh`) and fails if it doesn't reach "Done" or if its log reports an error concerning us. Why: compilation doesn't see registration errors, block state errors, or JSON recipe and tag errors, and a cloud session cannot launch the game.

## 2026-12-09 — Step 1: vanilla component, our own screen, no level yet
- The contents are the **vanilla** `minecraft:container` component (the one of Shulker boxes): the placed backpack's block entity reads and writes it on its own, destroying the item on the ground empties it, the tooltip shows it. No component of ours for the contents.
- Our own menu and screen (`BackpackMenu`, `BackpackScreen`) rather than the chest's: the slots must refuse what doesn't fit client-side too, and the sleeping bag slot (step 5) will need another layout. Since `MenuType`'s constructor is private in vanilla (opened by each loader), the menu type is built in the loader's module.
- The **level** (upgrades) is not added before step 7: without a level, a backpack has 27 slots; a level component added later will default to 0, without migration.
- No GameTests for now: this step's logic consists of vanilla rules, and the server start in CI checks registration, recipe and tag. To revisit when a rule of ours deserves an in-game test (step 2 or 3).
- No `core` package yet: no pure logic at this step; we don't put artificial code there.

## 2026-12-09 — Step 2: the placed backpack
- The block entity extends `BaseContainerBlockEntity`: the `minecraft:container` component goes by itself from the item to the block and back. Removing it never spills the contents (`preRemoveSideEffects` empty): they always go into the item, through the loot table (`copy_components`, like the Shulker box) or by being picked up.
- Plain right-click with the backpack in hand: nothing is placed (the gesture will be used to put it on the back); only the sneaking right-click places it.
- Pistons: the placed backpack pops and drops as an item (`PushReaction.POPPED`), with its contents.
- **GameTests on Fabric only** (`fabric/src/gametest`, run by `./gradlew build`, so by CI): the tested logic is in `common`, identical on both loaders; on the NeoForge side, the server start in CI checks loading. Rejected for now: a second test infrastructure on NeoForge.

## 2026-12-09 — Step 3: the worn backpack
- Two attachments per player: the full backpack (saved, never synced) and its **appearance** without contents (saved, synced to every client that sees the player): others see the backpack, not what is inside (SPEC.md §3). Both are copied on death, which only matters with keepInventory.
- The client only sends a message without contents, "backpack key pressed"; the server decides between opening and taking off depending on whether the player is sneaking.
- The worn backpack screen writes every change into the worn backpack itself and is only valid as long as **that same item** is worn by a living player: taking it off, swapping it or dying closes the screen.
- Death: on NeoForge, the backpack is added to the death drops list (`LivingDropsEvent`), which grave mods collect; Fabric has no equivalent, it is added to the world after death.

## 2026-12-09 — Step 4: rendering on the back, without a mixin
- The layer draws the **block model of the placed backpack**: a single model to evolve with the design.
- The layer finds the player through the entity id of its render state (`AvatarRenderState#id`) and reads the synced appearance: no data added to the render state, so no mixin on Fabric (which has no extraction event) and no duplicated code.
- Cape: `LivingEntityFeatureRenderEvents.ALLOW_CAPE_RENDER` (Fabric) and a render state modifier (NeoForge).
- **Screenshots in CI**: `screenshots.yml` (started by hand) runs the Fabric client test under a virtual screen (Xvfb, Mesa software OpenGL through EGL: SDL3 doesn't find a GLX visual on Xvfb) and publishes the images on the `screenshots` branch, rewritten each time. Accepted exception to the "single `ci-check` branch" rule: it is a results branch, pushed by CI. Why: a cloud session can neither launch the game nor download CI artefacts, but can read a branch.

## 2026-12-11 — Specialized slots: spyglass and lantern (SPEC.md §12 to §14)
Lyphmeno's request, choices left to the agent:
- **Storage**: a separate data component, `lyph_backpack:attachments` (same type as the vanilla contents, `ItemContainerContents`, one position per kind of slot), and not extra slots in `minecraft:container`. Why: upgrades will add rows to the grid without moving these items; hoppers and comparators don't see them; the contents tooltip doesn't mix them with the grid. The placed backpack keeps them in its block entity and copies them back into the item (implicit components, loot table).
- **Screen**: a panel to the right of the chest background, one slot per kind with a ghost icon. The sleeping bag (step 5) will take its place there.
- **Zoom key: C, in the "LyphBackpack" category** (handbook rule: a category named after the mod; "Lyph key category" read as the Lyph mod's category). C is also the vanilla "Save Toolbar Activator" key (creative): kept because Lyphmeno asked for it (OptiFine habit) and the conflict only matters in creative, holding C then a number; reported to Lyphmeno, who agreed (2026-12-11).
- **Zoom**: from ×1.5 to ×20, starts again from the starting zoom on each press (predictable); wheel ×1.15 per notch; smooth transition by exponential approach (about 0.1 s); sensitivity divided by the zoom then multiplied by the option. The maths lives in `core` (pure Java, tested).
- **Wiring** (checked in the 26.3 code): field of view through a **mixin on both loaders** (`CameraMixin`), because NeoForge's `ViewportEvent.ComputeFov` event also fires for the hand's field of view: using it would have enlarged the hand during the zoom, which the vanilla spyglass doesn't do. Mouse and wheel: events on NeoForge (`CalculatePlayerTurnEvent`, `InputEvent.MouseScrollingEvent`), mixins on Fabric, which has no API (`MouseHandlerMixin`, MixinExtras). On NeoForge, the sensitivity drop goes through the inverse of the vanilla formula (cube root, `ZoomMath#vanillaSensitivityFor`); on Fabric, the final movement is multiplied.
- **Vanilla spyglass in use**: our zoom is suspended, never stacked.
- **Lantern light**, three options studied:
  1. *Visual only*: safe and free, but a lantern that gives no light disappoints, especially when placed.
  2. *Real light made by us*: invisible light blocks following the player. Rejected: server-side block changes at every step, chunk rebuilds (stutter, even more with Sodium), conflicts with water, plants and other mods' blocks, and leftover blocks after a crash.
  3. *Reduced effect* (night vision, aura): rejected, it is a gameplay gain the lantern doesn't have in vanilla.
  **Choice**: **placed** backpack, real block light (block state property `lantern_light`, the game's light engine, free and Sodium-compatible); **worn** backpack, visual, plus real light **delegated to dynamic lights mods** when they are there: LambDynamicLights compat (Fabric and NeoForge, client), which already computes this light for items held in hand and is made to work with Sodium. Without them, vanilla behaviour: a worn item gives no light.
- **LyphCore embedded** (0.1.0, handbook, ENGINEERING.md) for the zoom options, all `Scope.CLIENT`.
- **Zoom sounds (added on 2026-12-11, Lyphmeno's request)**: those of the vanilla spyglass (`SPYGLASS_USE`, `SPYGLASS_STOP_USING`), heard by everyone as in vanilla. The client plays them immediately for itself and sends `ZoomPayload`; the server (`ZoomSounds`) plays them to the other players, excluding the zooming player. It only accepts a start with a spyglass in the worn backpack, and a single start before each end, so a client cannot make others hear more than the vanilla spyglass.

## 2026-12-11 — Lantern on and off, and swinging (SPEC.md §14)
Lyphmeno's requests: switch the lantern off without a new item, see from behind that it is off, see it move when someone runs.
- **Gesture**: right-click on the lantern in the backpack screen (empty cursor). No extra key, works worn and placed, and a left click still takes the lantern out. Rejected: a key (one more key for a rare action), sneak + use on a placed backpack (doesn't cover the worn one).
- **Storage**: a separate `lyph_backpack:lantern_unlit` component, present only while off, rather than changing the `attachments` component's format (existing backpacks keep loading). Putting a lantern in lights it: the state belongs to the hook, and a new lantern comes in lit.
- **Look of a switched-off lantern**: the lantern's own model drawn darker than the light around it (a third of the block and sky light), and the lit one drawn at full block light, glowing. Rejected for now: a dedicated "unlit lantern" model with a dark-glass flame, which needs a texture of our own derived from vanilla's (Mojang's assets aren't ours to copy) and an extra model per lantern, and would only cover vanilla lanterns. Revisit with the final visuals (ROADMAP, step 8).
- **Sounds**: vanilla's `CANDLE_EXTINGUISH` and `FLINTANDSTEEL_USE`. The click runs on both sides; `Level#playSound` with the clicking player excluded makes the client hear it at once and the server play it to the others (handbook, STYLE.md, "Sounds").
- **Swinging**: a damped pendulum per axis in `core` (`LanternSwing`, pure Java, tested), driven by the change of the wearer's velocity in their own frame, so any frame rate gives the same motion; only 30% of a change is passed on, because players reach full speed in a few ticks (a true pendulum would fly up), and swings are capped at about 35°. A sway with each step (vanilla's arm-swing frequency) is added from the walk animation. Each client computes it from the positions it draws: nothing is synced, and every player in view swings. Teleports (portals included) are ignored.

## 2026-12-12 — The spyglass on the backpack (SPEC.md §13)
Lyphmeno's request, in game: see the stored spyglass, hidden while it is used, and in the hand while zooming.
- **On the backpack**: the stored item's own model in its in-hand look (display context `NONE`: the 3D tube for the vanilla spyglass), upright against the left side, the lantern hanging on the right. Worn and placed. Another mod's spyglass keeps its look.
- **While zooming**: it leaves the backpack and is **held to the eye, main arm raised**, exactly like a vanilla spyglass in use, in third person and for the players around. Done by filling the player's render state as vanilla does for a spyglass in use (`SPYGLASS` arm pose, `heldOnHead`), so vanilla's arm pose and hand layer draw it. First-person view is unchanged (no scope overlay, the hand stays as it is).
- **Who zooms is synced**: a player attachment, `lyph_backpack:zooming`, synced to every tracking client and never saved, set by the server on `ZoomPayload` (`WornZoom`, formerly `ZoomSounds`, which keeps the same rules: a start only with a spyglass, once before each stop). The local player uses its own zoom state, without waiting for the server.
- **Wiring**: the arm pose is read before any layer runs, so the render state must be changed once extracted. NeoForge has an API for it (render state modifier, already used for the cape); Fabric has none, hence a Fabric-only mixin, `AvatarRendererMixin` (COMPATIBILITY.md). Rejected: drawing the spyglass at the eye from our layer, which cannot raise the arm.

## 2026-12-12 — Upgrades: crafting grid, compass, extra rows (SPEC.md §10 and §15)
Lyphmeno's decisions:
- **3×3 crafting grid in the backpack screen**: given by an **upgrade item** to craft. Not always there, and not stored in a specialized slot: once applied, the backpack has it.
- **Compass**: one more **specialized slot**, on the model of the spyglass and the lantern. With a compass in the worn backpack, a small animated compass shows in a corner of the screen and points to its target, like the one held in hand. Switched on and off like the lantern (right-click on the slot, sound heard by everyone).
- **Extra rows**: the cost is still open. The phantom membrane appeals (almost useless in vanilla) but is tedious to get; it could serve another upgrade instead.
- **How upgrades are applied**: still open. Lead: the smithing table, like diamond → netherite.

## 2026-12-12 — Compass slot (SPEC.md §15)
Lyphmeno's request (compass slot, corner display, on and off like the lantern); choices left to the agent:
- **Corner display**: the compass item drawn by the game's GUI item rendering (`GuiGraphicsExtractor#item` with the wearer as holder), as in the hotbar: needle, target, wobble and other mods' compasses come for free. A HUD element on each loader (Fabric `HudElementRegistry`, NeoForge `RegisterGuiLayersEvent`), no mixin. 16 px, 4 px from the edges, **top left by default** (the corner with nothing in vanilla outside F3), hidden with F1, in spectator mode and with F3.
- **Switching off, generalized**: the lantern's on/off state became a property of the slot kind (`BackpackAttachment#switchable`), with one marker component per kind (`lantern_unlit`, `compass_off`) and the same key in the placed backpack's data. The lantern keeps its component and data names: existing backpacks load unchanged. The screen syncs the switched-off kinds as a bit mask.
- **Switch sound**: vanilla's `LODESTONE_COMPASS_LOCK`, pitch 0.8 when switched off. A proposal, to be confirmed by ear (handbook, STYLE.md).
- **On the backpack**: the compass is drawn flat on the front pocket, the only free face (spyglass and lantern on the sides). Its needle is computed like an item frame's, from where the backpack is and the way the pocket faces (`ItemOwner` of our own). For the local player, the wearer is not passed as the holder: the game would apply to it the wobble it keeps for the compass in hand, shared with this one (consequence: on your own back, a recovery compass spins; others' backs and the corner display are right).

## 2026-12-12 — How upgrades are applied (SPEC.md §10 and §16)
Proposal sent to Lyphmeno (three options: smithing table, crafting table, anvil). His answers:
- **Smithing table**, kept: template + backpack + material, like diamond → netherite.
- **Leather is the upgrading resource**: the **backpack upgrade template** is made of leather. **Amethyst is kept for a later upgrade.**
- **Costs must stay easy to get**: the materials proposed for the rows (rabbit hide, armadillo scute, shulker shell, phantom membrane) were found tedious; the cost of extra rows is open again.
- **Ender pocket** (open the ender chest from the backpack): liked, added to the list of upgrades.
- **Seeing a backpack's upgrades**: Lyphmeno asked between a menu and a display like enchantments. Agent's choice: **lines in the tooltip, like enchantments** (grey, under the name), before any visual on the backpack. Why: the vanilla model for "what this item has", seen everywhere an item is shown (inventory, creative, recipe viewers), no extra screen to maintain; the backpack screen already shows what an upgrade gives (the grid). Rejected: a dedicated menu, one more screen for a few lines of information. The look on the backpack comes with the final visuals (ROADMAP, step 8).
- **Recipe type of our own**, `lyph_backpack:backpack_upgrade` (a smithing recipe: template, addition, upgrade name), rather than vanilla's `smithing_transform`: it refuses a backpack that already has the upgrade (vanilla's would take the materials for nothing) and keeps one marker component per upgrade, so upgrades add up. Still data-driven: a modpack changes the template or the material in JSON.
- **Upgrades are permanent**, like netherite (proposal accepted by default; to revisit if Lyphmeno wants to take one off).

## 2026-12-12 — The crafting grid in the backpack screen (SPEC.md §16)
- **Its slots come after the player's** and always exist, active only with the upgrade (a data slot tells the client). Why: the existing slot numbers (grid, specialized slots, inventory) don't move, for other mods (sorting, recipe viewers) and our own code; one menu type for both cases.
- **Nothing stored**: a transient grid emptied into the inventory on close, like a crafting table. Why: no duplication when the worn backpack is swapped or the placed one broken during crafting; each player at a placed backpack has their own grid.
- **No recipe book for now**: the menu is not a `RecipeBookMenu`. Why: it would bring the recipe book button and its placement logic into a screen whose final look comes with step 8; recipe viewers (JEI, REI, EMI) can still fill the grid later through their own compat. To revisit if Lyphmeno wants it.
- **Template texture and recipe** (four leather around a string) are placeholders until the final visuals.

## 2026-12-12 — All upgrades at once, costs to adjust later (SPEC.md §17 and §18)
Lyphmeno: "fais toutes les améliorations… on fera les modifications plus tard". Agent's choices:
- **Extra rows: a chest per row, up to 7 rows (63 slots).** Lyphmeno suggested going "up to 64"; a backpack grid is 9 slots wide, so 63 is the nearest. Why a chest: the cheapest, most obvious "more room" material, in line with "easy to get"; the template's leather is the real cost. Why 7 rows: one past vanilla's double chest (6 rows), still fits the screen at GUI scale 2 on a 1280×720 window (checked on the screenshot `all_upgrades_seven_rows`).
- **Ender pocket: an ender chest.** It already costs obsidian and an eye of ender, enough for what it gives.
- **Upgrades have levels**: one integer component per upgrade (`lyph_backpack:extra_rows` 1 to 4, `crafting_grid` and `ender_pocket` 1). The crafting grid's component was a unit marker for a few hours (never released); a dev backpack made with it loses that upgrade.
- **One menu type per size** (`backpack` for 3 rows, `backpack_4_rows` to `backpack_7_rows`), like vanilla's `generic_9xN`. Why: the client must know the size when the screen opens, before any contents arrive; a menu type says it with no loader-specific opening data (Fabric's extended menu types, NeoForge's `IContainerFactory`).
- **The placed backpack keeps its rows itself** (`extra_rows` in its NBT, given back as a component when collected), since its grid must be sized before the contents are read.
- **Ender pocket through vanilla's menu button click** (`clickMenuButton`), no payload of our own. Opening the ender chest closes the backpack screen, like opening any other container; reopening the backpack is one key away.

## 2026-12-13 — Tabs in the backpack window, styled tooltips (SPEC.md §10, §16, §18)
Lyphmeno on the first look: "pas beau et pas pratique"; wants the crafting grid shown beside the backpack and hideable, the ender chest as a tab, nicer tooltip texts (colours, short, italic, English then French).
- **Ender chest inside the backpack window**, as a tab: its 27 slots are part of the backpack menu (last, after the crafting result), active only on that tab. Why: no closing and reopening, and it replaces the button that did not open for Lyphmeno. The ender container is the player's own (`getEnderChestInventory`), so two players at a placed backpack each see theirs.
- **Tabs on the left, like the recipe book's**, not on top like the creative inventory's: a 7-row window is as tall as the screen at GUI scale 2 on a 1280×720 window, and top tabs were cut off (screenshot). Vanilla sprites are drawn as they are (`recipe_book/tab`, `tab_selected`), not copied.
- **Hiding the crafting grid is client-only** and kept for the game session (a static field), not saved: a small comfort choice, not worth a config option yet.
- **Tooltip colours**: muted RGB colours per upgrade rather than the 16 chat colours, a small ◆ mark, italic dark grey details on Shift: the "classy" style of many mods. Shift is read through a hook set by each loader's client entry (`UpgradeTooltip.detailsKeyDown`), so the item class never touches client code.

## Open
- The mod's licence (provisionally "All Rights Reserved").
- Gesture to sleep from the backpack (SPEC.md §5, proposed: N key).
