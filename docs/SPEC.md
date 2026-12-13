# LyphBackpack specification

What the mod does, from the player's point of view, and what happens in edge cases. Choices marked **(proposed)** are waiting for Lyphmeno's validation (questions at the bottom of the page); the rest is decided (DECISIONS.md).

_Last updated: 2026-12-11._

## 1. Items

| Item | Form | Role |
|---|---|---|
| Backpack | Item (stack of 1) and block | Portable inventory, worn on the back or placed |
| Sleeping bag | Item of the LyphSleepingBag mod (optional), attached to the backpack | Sleep anywhere, without a respawn point |

Placeholder visuals until the design is done (the handbook's STYLE.md; reference chosen by Lyphmeno: the "Camping Backpack", a Bedrock add-on): one cubic 16×16 model is used for the item, the placed block and the worn backpack.

## 2. Backpack contents
- **27 slots** (a single chest) to start with. The size comes from the backpack's **level** (data component), so upgrades add rows without changing the save format.
- The contents live **in the item** (data component), like a Shulker box: they follow the backpack when it is thrown, picked up, placed or worn.
- **What doesn't fit in a backpack**: the items the game already refuses in a portable container (Shulker boxes, other backpacks: `Item#canFitInsideContainerItems`), plus the data tag `lyph_backpack:not_storable` (empty by default, for modpacks). So **no backpack inside a backpack**, neither directly nor through a Shulker box. The backpack doesn't fit in a bundle or a Shulker box either.
- Opening the backpack shows a chest screen, with the backpack's name (renamable at an anvil), plus a panel of **specialized slots** on the right: spyglass and lantern (§12 to §14), and the sleeping bag if LyphSleepingBag is installed (§5).

## 3. Wearing the backpack
- The worn backpack comes **in addition to** armour: chestplate, elytra and backpack coexist.
- **Without a slot mod**: the worn backpack is stored on the player (the loader's data attachment), saved with them.
- **With a slot mod**: it goes into its "back" slot (§9).
- **Putting it on**: right-click in the air with the backpack in hand, like armour. If a backpack is already worn, the two are swapped.
- **Taking it off**: the "open backpack" key while sneaking → it goes into the empty hand, otherwise into the inventory, otherwise it is dropped on the ground in front of the player as an item.
- **Opening the worn backpack**: a key (default **B**), only if no screen is open.
- **Opening a backpack held in hand**: no. A backpack opens worn or placed, not from the inventory: that is what makes wearing it meaningful.
- Visible on the back for every player; pushed outwards when a chestplate is worn; hidden if the player is invisible. The player's cape is hidden while a backpack is worn.
- Other players see the backpack but **not its contents**: only the appearance (level, sleeping bag present, specialized slots) is synced.

## 4. Placing the backpack
- **Placing**: sneak + right-click on a block, backpack in hand. Faces the player. Not a full block (small shape), can be waterlogged.
- **Opening**: right-click on the placed backpack. Several players can open it at the same time and see the same contents live, like a chest.
- **Picking up**: sneak + right-click with an empty hand → the backpack goes straight onto the back if it is free, otherwise into the inventory.
- **Breaking** (by hand, fast): the backpack drops **as an item with all its contents**, like a Shulker box. Contents are never scattered.
- **Explosion**: same rule (the item drops, intact).
- **Hoppers and comparators**: the placed backpack behaves like a chest (filling, emptying, signal).
- The placed backpack is not a respawn point and does nothing else.

## 5. Sleeping bag (with LyphSleepingBag only)
The sleeping bag is a separate, optional mod, **LyphSleepingBag** (DECISIONS.md, 2026-12-09): it defines the item (16 colours, tag `lyph_sleepingbag:sleeping_bags`) and all the sleeping rules (26.3's straw bed rule: never a respawn point, refused without explosion in the Nether and the End). LyphBackpack goes only through its public API, version 1 (`io.github.lyphmods.sleepingbag.api.SleepingBags`, see LyphSleepingBag's docs/API.md).

If LyphSleepingBag is installed:
- **Dedicated slot** in the backpack screen: accepts only an item for which `SleepingBags.isSleepingBag(stack)` is true. A sleeping bag is attached there, removed, or swapped for another colour. The attached item is kept in the backpack's data component, with the contents: it follows the backpack everywhere (worn, placed, thrown, death).
- **Rendering**: the roll is drawn on the backpack (worn, placed, as an item) in the colour given by `SleepingBags.color(stack)`. While the wearer sleeps, `SleepingBags.isInSleepingBag(player)` is true (client-side too, without networking) and the roll is hidden on the backpack.
- **Sleeping**: with a worn backpack that has a sleeping bag attached, a key **(proposed: N)** sends "sleep" to the server, which calls `SleepingBags.trySleep(player, item in the slot)`. LyphSleepingBag unrolls the sleeping bag at the player's feet, in the direction they are looking, applies every rule and shows the refusal messages itself. LyphBackpack handles no sleeping message and no sleeping rule.
- **The item never leaves the slot** during sleep (`trySleep` only reads it): on waking, there is nothing to give back, the sleeping bag is "rolled back onto the backpack" without doing anything.
- **Backpack taken off or placed during sleep** (command, another mod, slot mod) **or sleeping bag removed from its slot**: LyphBackpack calls `SleepingBags.rollUp(player)`, which wakes the player and rolls up the unrolled bag. A sleeping player cannot open, take off or place their backpack themselves; this case therefore always comes from outside.
- **"Backpack with sleeping bag" recipe**: backpack + any sleeping bag of the tag, result with that sleeping bag attached (its colour is kept). Conditional recipe, active only if LyphSleepingBag is loaded.
- The mod is declared as an **optional** dependency (`suggests` on Fabric, `type = "optional"` on NeoForge).

Without LyphSleepingBag: no slot, no rendering, no key, no recipe, and no API class is loaded. If LyphSleepingBag is removed from a world, the attached sleeping bags are lost (Minecraft's normal behaviour when a mod is removed).

## 6. Player death
- **Without keepInventory**: the worn backpack drops **as an item, with its contents**, along with the rest of the inventory. It can therefore burn (§7) or despawn after 5 minutes, like the rest. Protection (a grave) will come from a future basic Lyph mod, not this one.
- **With keepInventory**: the player respawns with the backpack on their back.
- With a slot mod, that mod handles death (its own keeping rules).

## 7. The backpack as an item on the ground
- Destroyed by lava, fire, a cactus or the void: **the contents drop** (except in the void), like a destroyed Shulker box.
- Not fire resistant.

## 8. Multiplayer and safety
- Every rule is applied by the server; the client only sends "open", "take off", "sleep", and the start and end of the zoom (for sounds).
- **No duplication**: a backpack screen closes as soon as the backpack is no longer where it was opened (backpack taken off, broken, moved, player dead or too far). The backpack itself cannot be moved while it is open.
- Only one player can open the backpack they wear: themselves.
- A server must have the mod; a client without the mod cannot join (registered content).

## 9. Slot mods (compat/)
- If a slot mod is present, the backpack is worn in **its** "back" slot, and all the rules of §3 apply (key, rendering, death handled by the mod).
- A backpack already worn through the attachment (mod added mid-game) stays worn and usable; the next backpack put on goes into the mod's slot.
- **All three mods are supported** (Accessories, Trinkets Updated, Curios), each in its own `compat/` package, as soon as it exists for the game version: in 26.3, Trinkets Updated (Fabric and NeoForge) and Curios (NeoForge); Accessories when it moves to 26.x (COMPATIBILITY.md).
- If several are present, only one is used, in this order: Accessories, then Curios (NeoForge), then Trinkets Updated. Accessories and its compatibility layers already absorb the slots of Curios and Trinkets.
- Without any of these mods, nothing is missing: the worn backpack stays compatible with elytra and chestplates.
- **Later, at the very end**: without a slot mod, a "back" slot added to the inventory screen, for clarity.

## 10. Upgrades (later)
- No iron, diamond, netherite tiers: a theme of its own (amethyst?), to be decided with the design.
- Technically: each level adds a row (27 → 36 → 45 → 54). An upgraded backpack keeps its contents.
- **Decided on 2026-12-12** (DECISIONS.md):
  - **Crafting grid**: a 3×3 grid in the backpack screen, given by an **upgrade item** to craft. A backpack only has it once upgraded; it doesn't take a specialized slot.
  - **Compass**: a specialized slot (§15), not an upgrade.
  - **Extra rows**: a chest per row, four times (§17).
  - **How an upgrade is applied** (decided 2026-12-12): at the **smithing table**: backpack upgrade template (made of leather) + backpack + the upgrade's material. The backpack keeps its contents, its slots and its other upgrades. A backpack that already has the upgrade is refused (nothing is consumed). Upgrades are permanent.
  - **Tooltip** (2026-12-13): "27/63 slots used" in grey, then one line per upgrade: a small brown mark, its name in its own muted colour (crafting grid leather gold, extra rows sky blue with its level, ender pocket ender purple); "Hold Shift for details" in dark grey italics, and with Shift a short dark grey italic line under each upgrade. English first, French when the game is in French.
  - **Upgrades**: crafting grid (§16), extra rows (§17), ender pocket (§18); amethyst kept for a later one. Costs provisional, to adjust after playing (Lyphmeno, 2026-12-12).

## 11. Out of scope (for now)
Filters, automatic pickup, built-in tools, fluid tanks, colours of the backpack itself: none of this without an explicit decision.

Lyphmeno's idea (2026-12-08), to be decided later: **a backpack + elytra fusion**.

## 12. Specialized slots (2026-12-11)
Separate slots, to the right of the grid, each accepting only one kind of item and giving the backpack an effect. Same model for all of them: spyglass (§13), lantern (§14), compass (§15), and later the sleeping bag (§5).
- **One slot per kind**, one item per slot. What a slot accepts is an **item tag** (`lyph_backpack:spyglasses`, `lyph_backpack:lanterns`, `lyph_backpack:compasses`), so modpacks can add other mods' items.
- The stored item **follows the backpack everywhere**, like its contents: worn, placed, picked up, thrown, death, creative tab (middle click with data). It is kept in a separate data component, `lyph_backpack:attachments`, not in the 27 slots: upgrades (§10) can add rows without moving it.
- **Hoppers** only see the grid, never the specialized slots (a hopper doesn't steal the lantern of a placed backpack).
- A backpack **destroyed on the ground** (lava, cactus…) also drops its slot items.
- **Other players** see the slot items (the lantern on the back): they are part of the synced appearance, unlike the grid contents.
- Shift-click from the inventory: a spyglass, a lantern or a compass goes to its slot first if it is free, otherwise into the grid.

## 13. Spyglass slot: the zoom (2026-12-11)
Lyphmeno's decision (handbook, BRAND.md): the zoom exists only while a spyglass is stored in its slot of the **worn** backpack. It is not a LyphEssentials module.
- **Held key** (default **C**, Options › Controls, "LyphBackpack" category): the field of view narrows while it is held, and comes back when it is released.
- **Mouse wheel while held**: adjusts the zoom (up, closer), between ×1.5 and ×20; the wheel then doesn't change the selected hotbar item. Each new press starts again from the starting zoom.
- **Mouse**: sensitivity drops with the zoom (divided by the zoom factor), to aim as finely as at normal view.
- **Options** (LyphCore's Lyph menu, per player): starting zoom (×1.5 to ×10, default ×4), smooth transition (yes by default; otherwise the zoom is immediate), sensitivity while zooming (×0.25 to ×2 of the automatic drop, default ×1).
- **No scope overlay**: no black mask like the spyglass in hand, the view stays free; the spyglass sounds play at the start and end of the zoom, **also heard by the players around**, as with the spyglass in hand (the client tells the server, which plays them to the others; the player themselves hears them immediately, without waiting for the server).
- Conditions, checked every frame: backpack worn with a spyglass in its slot, player alive, not in spectator mode, no screen open. As soon as a condition fails, the zoom stops (smoothly if the transition is smooth).
- **Edge cases**:
  - backpack taken off, placed, swapped or dropped during the zoom: the zoom stops;
  - spyglass removed from its slot (that requires opening the screen, which already cuts the zoom): no zoom on the next press;
  - death: the zoom stops; with keepInventory, it comes back on the next press;
  - **vanilla spyglass held in hand and used**: it keeps its vanilla behaviour (overlay, ×10 zoom) and our zoom is suspended while it is scoping, so the two never stack;
  - third-person view: the zoom works too (it narrows the camera);
  - other players: they see the spyglass at the zoomer's eye (below);
  - server or client without the mod: cannot connect (the mod adds an item and a block, it must be on both sides). The zoom itself is client-side; only its start and end are sent to the server, for the sounds (see "No scope overlay").

- **Visible** (Lyphmeno, 2026-12-12): the spyglass is strapped upright against the left side of the backpack, worn or placed, with its own in-hand model (another mod's spyglass keeps its look). **While zooming** it leaves the backpack and is held to the eye, main arm raised, like a vanilla spyglass in use: seen in third person and by the players around. In first person, nothing changes (the hand stays as it is).

## 14. Lantern slot (2026-12-11)
- Accepts lanterns: lantern, soul lantern, the eight copper lanterns, and other mods' lanterns through the tag `lyph_backpack:lanterns` (which includes `#c:lanterns` if it exists).
- **Visible**: the lantern hangs on the side of the backpack, worn or placed, with its own model (another mod's lantern keeps its look).
- **Light** (choice detailed in DECISIONS.md, 2026-12-11):
  - **placed backpack**: real block light, at the level of the stored lantern (15 for a lantern, 10 for a soul lantern), through the game's light engine: nothing to make work with Sodium;
  - **worn backpack**: the lantern gives light **if a dynamic lights mod is installed** (LambDynamicLights, Fabric and NeoForge): the player then emits their lantern's light, as if they held it in hand. Without such a mod, it is only visible, like a lantern held in hand in vanilla.
- No gameplay effect instead of light (night vision or other): that would be cheating compared with vanilla.
- **On and off** (Lyphmeno, 2026-12-11): in the backpack screen, **right-clicking the lantern with an empty cursor** switches it off, and again on; the lantern stays in its slot (a left click still takes it out). Switched off, it gives no light at all (neither placed nor with LambDynamicLights), it is drawn darker than its surroundings on the backpack, and dimmed in its slot. Lit, it is drawn glowing (full block light). Putting a lantern into the slot lights it. The state follows the backpack like its slots (component `lyph_backpack:lantern_unlit`, present only while off).
- **Sounds** (heard by everyone, handbook STYLE.md): candle blown out when switched off, flint and steel when lit again.
- **Swinging** (Lyphmeno, 2026-12-11): on the worn backpack, the lantern hangs from its hook like a pendulum. It lags behind when its wearer sets off, swings forward when they stop or turn, sways with each step while walking or running, then settles. Every player in view sees it (computed on each client from what it draws). On a placed backpack, it stays still.

## 15. Compass slot (2026-12-12)
Lyphmeno's decision (DECISIONS.md, 2026-12-12): a third specialized slot, on the model of the spyglass (§13) and the lantern (§14).
- **Accepts compasses**: compass (lodestone compass included: it is a compass with a target), recovery compass, and other mods' compasses through the tag `lyph_backpack:compasses` (which includes `#c:compasses` if it exists). One compass, like the other slots; it follows the backpack everywhere (§12).
- **Corner display**: while the backpack is **worn** with a compass in its slot, switched on, a small compass (16 px, the size of a hotbar item) shows in a corner of the screen. It is **the compass item itself, drawn as in the hotbar**, with its wearer as holder: its needle turns and points to the same target as the compass held in hand (spawn point, lodestone, last death point), with the same wobble. Another mod's compass keeps its own look and behaviour, without code of ours.
- **Corner**: chosen in the options (LyphCore's Lyph menu, per player): top left (default), top right, bottom left, bottom right, 4 px from the edges.
- **Hidden** when the interface is hidden (F1), in spectator mode, or while the debug screen (F3) is open; it doesn't change anything else on screen.
- **On and off**: in the backpack screen, **right-clicking the compass with an empty cursor** hides the corner display, and again shows it; the compass stays in its slot (a left click still takes it out). Off, it is dimmed in its slot, like a switched-off lantern. Putting a compass into the slot switches it on. The state follows the backpack like its slots (component `lyph_backpack:compass_off`, present only while off).
- **Sound** (heard by everyone, handbook STYLE.md): the lodestone compass lock sound, a little lower when switched off (proposal, to be confirmed by ear).
- **Visible**: the compass is drawn flat on the backpack's front pocket, worn or placed, with its own model; its needle points like an item frame's compass (towards its target from where the backpack is).
- **Edge cases**:
  - backpack placed: no corner display (the backpack isn't worn); the compass shows on its pocket;
  - backpack taken off, swapped, dropped: the corner display disappears at once; it comes back as soon as a backpack with a switched-on compass is worn;
  - death: the backpack drops with its compass (§6); with keepInventory, the display stays;
  - **lodestone compass**: points to its lodestone; if the lodestone is broken or in another dimension, its needle spins, as in hand;
  - **recovery compass**: points to the wearer's last death point; without one, or in another dimension, it spins, as in hand;
  - **Nether and End**: the needle of an ordinary compass spins, as in hand;
  - **other mods' compasses**: accepted through the tag; drawn by the game's item rendering, so a compass whose needle uses the vanilla model system works as in hand;
  - **other players**: they see the compass on the backpack (synced appearance); the corner display is only for the wearer;
  - **compass also held in hand**: both are shown, nothing special;
  - **server or client without the mod**: cannot connect (§13); the display itself is client-side and needs nothing from the server beyond the synced appearance.

## 16. Crafting grid upgrade (2026-12-12)
- **Template**: "Backpack Upgrade Template", crafted from leather (provisional recipe: four leather around a string; placeholder texture until the final visuals).
- **Applying it**: smithing table, template + backpack + **crafting table**. The result is the same backpack, contents, slots and switched-off states kept, plus the upgrade. Refused if the backpack already has it.
- **Tooltip**: "Crafting Grid" (see §10).
- **In the backpack screen** (worn or placed): a 3×3 grid and its result slot in a panel on the left of the chest grid, working like a crafting table (vanilla recipes and other mods' recipes, shift-click on the result crafts as much as possible into the inventory). Without the upgrade, the panel isn't there.
- **Shown or hidden** (2026-12-13, Lyphmeno: to see it beside the backpack, not in place of it): a crafting table tab on the left of the window (or of the panel) shows or hides the panel; the choice is kept until the game closes. Hidden, what is in the grid stays there until the screen closes.
- **Later**: recipe viewers (JEI, EMI, REI) filling the grid from their recipe list (Lyphmeno, 2026-12-13: "on verra plus tard").
- **The grid holds nothing**: like a crafting table, what is left in the grid goes back to the player's inventory (or drops at their feet if it is full) when the screen closes. Nothing is stored in the backpack: no duplication or loss when it is taken off, picked up or broken during crafting (the screen closes, the grid empties into the inventory).
- **Several players** on a placed backpack: each has their own grid (like each player at a crafting table).
- **Hoppers** don't see the grid.
- **Edge cases**: the worn backpack taken off or swapped while crafting closes the screen, the grid goes back to the inventory; death while the screen is open: the grid empties into the inventory before death drops, like a crafting table; server without the mod: cannot connect.

## 17. Extra rows upgrade (2026-12-12)
- **Applying it**: smithing table, template + backpack + **chest**: one row more each time, from 3 rows (27 slots) up to **7 rows (63 slots)**. A backpack at 7 rows is refused (nothing consumed). Tooltip: "Extra Rows I" to "IV".
- **Screen**: the backpack grid grows by one row per level; the inventory, the side panels and the crafting grid stay in place relative to the top.
- **Contents**: kept where they are; the new row is empty. Worn, placed, picked up, broken, death: the size and everything in it follow the backpack.
- **Hoppers** see every row of a placed backpack.
- **Edge cases**: a backpack never shrinks (upgrades are permanent), so nothing can be lost to a smaller size.

## 18. Ender pocket upgrade (2026-12-12)
- **Applying it**: smithing table, template + backpack + **ender chest**. Tooltip: "Ender Pocket".
- **Screen** (2026-12-13): two tabs on the left of the window, under the crafting panel: the backpack and the ender chest. The ender chest tab shows the player's own ender chest (27 slots) in place of the backpack grid, in the same window; the title becomes "Ender Chest"; the ender chest's opening and closing sounds are heard around when switching. The specialized slots and the crafting grid stay.
- **Shift-click** on the ender chest tab: inventory ↔ ender chest; on the backpack tab: as before.
- **Valid anywhere**: no block is involved, so it stays open while moving; it closes with the backpack screen.
- **Placed backpack**: each player sees their own ender chest.
- **Edge cases**: a tab clicked with an item on the cursor keeps the item; a modified client asking without the upgrade gets nothing; the hidden backpack rows take no clicks.

## Open questions (Lyphmeno)
Answered on 2026-12-08 (DECISIONS.md). Remaining:
1. Gesture to sleep (§5, proposed: N key).
2. The mod's licence.
