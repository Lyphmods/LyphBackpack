# In-game testing

What Lyphmeno must check himself, one section per feature, **on both loaders**: `./gradlew :fabric:runClient` and `./gradlew :neoforge:runClient`.

## Setup (2026-12-08)
- The game starts on each loader, and LyphBackpack shows up in the mod list (Mod Menu on Fabric if installed, "Mods" button on NeoForge).
- The log contains the line `LyphBackpack loaded`.
- Known limit at the time: the mod didn't add anything in game yet.

## Step 1: the backpack as an item (2026-12-09)
- The backpack is in the "Tools & Utilities" creative tab, after the bundles, with a placeholder texture.
- Recipe (placeholder): string, leather, string / leather, chest, leather / leather, leather, leather.
- It doesn't stack.
- It can be put neither in a bundle nor in a Shulker box.

## Step 2: the placed backpack (2026-12-09)
- Sneak + right-click on a block, backpack in hand: the backpack is placed, facing you (placeholder model: a brown block with a pocket). Right-click **without** sneaking: nothing is placed.
- Right-click on the placed backpack: the backpack screen (chest background). Opened by two players at once: they see the same contents live.
- Shulker boxes and backpacks are refused in the screen (click and shift-click).
- Sneaking, empty hands, right-click: the backpack comes back into the inventory with its contents.
- Breaking it (hand, pickaxe, TNT explosion, piston): a single item drops, and it keeps its contents; in creative too, if it isn't empty.
- Placed in water: it is waterlogged, the water stays.
- A hopper fills and empties it; a comparator gives a signal according to how full it is.
- Thrown into lava with contents: the backpack disappears and its contents drop into the lava.

## Step 3: the worn backpack (2026-12-09)
- Right-click in the air, backpack in hand: it disappears from the hand (worn). With a backpack already worn: the two are swapped.
- B key (Options > Controls, "LyphBackpack" category): the worn backpack's screen opens, with its contents. Nothing happens if another screen is open.
- Sneak + B: the backpack comes back into the empty hand (otherwise the inventory, otherwise the ground).
- Picking up a placed backpack (sneaking, empty hands): it goes straight onto the back if the back is free.
- Disconnect and come back: the backpack is still worn, with its contents.
- Die without keepInventory: the backpack drops with its contents. With `/gamerule keepInventory true`: it is still worn on respawn.
- In multiplayer, another player cannot open someone's worn backpack.

## Step 4: rendering on the back (2026-12-09)
Already seen in CI on Fabric (screenshots on the `screenshots` branch): the backpack sits on the back, pocket outwards, and follows the body when sneaking. To check in game:
- **On NeoForge** too (CI takes no screenshots there).
- In third-person view (F5), from behind and in profile; swimming and flying with elytra.
- With a chestplate: the backpack doesn't go into the armour.
- With a cape: it disappears while the backpack is worn, and comes back when it is taken off.
- Invisibility effect: the backpack disappears too.
- In multiplayer: another player sees the backpack on your back.
- Known limit: the backpack doesn't show in first-person view (like armour).

## Specialized slots: spyglass and lantern (2026-12-11)
**Validated on Fabric on 2026-12-12**: screen and panel; worn lantern light with LambDynamicLights (now in the development clients). Still to check: the rest of this section on Fabric, all of it on NeoForge.
Already seen in CI on Fabric (screenshots `zoom_off`, `zoom_on`, `placed_facing_north_and_east`, `worn_from_behind`): lantern hanging on the worn and placed backpack, zoom active without enlarging the hand. To check **on both loaders**:
- **Screen**: a panel to the right of the grid with two slots (spyglass at the top, lantern at the bottom), ghost icons when they are empty. They refuse everything else; shift-click from the inventory puts a spyglass or a lantern into its slot. A click in the panel doesn't drop the held item.
- **Zoom** (worn backpack, spyglass in its slot): holding C zooms, releasing comes back; the wheel adjusts the zoom while held without changing the hotbar item; the mouse is slower while zooming; spyglass sounds at the start and the end, **also heard by a second player nearby** (server with two clients), once each. Without a spyglass, or with the backpack taken off or placed, nothing happens. **Especially on NeoForge**: sensitivity (goes through the inverse of the vanilla formula) and the wheel.
- **Vanilla spyglass in hand**: right-click, vanilla overlay and zoom; C during that time doesn't zoom further.
- **Options**: Escape menu › Lyph button › LyphBackpack: starting zoom, smooth zoom (disabled: immediate jump), sensitivity.
- **Key**: C is also vanilla's "Save Toolbar Activator" (creative); check that both stay usable and that the key can be changed in Options › Controls.
- **Lantern**: hangs on the side of the worn backpack (visible to other players) and the placed backpack, with its own look (lantern, soul, copper). Placed backpack: it gives light like the lantern (15, or 10 for the soul lantern); removing the lantern turns it off.
- **With LambDynamicLights** (Fabric and NeoForge): at night, a player wearing a backpack with a lantern lights up their surroundings. Without this mod, the worn lantern gives no light (intended).
- **Death**: the backpack drops with its spyglass and lantern; a backpack burnt in lava drops them.

## Upgrades: the crafting grid (2026-12-12)
Seen in a screenshot on Fabric (`crafting_grid_in_the_backpack_screen`). To check **on both loaders**:
- **Template**: crafting table, four leather around a string → "Backpack Upgrade" (placeholder texture). Its tooltip says "Applies to: Backpacks", "Ingredients: Crafting Table". In the creative menu, after the backpack.
- **Smithing table**: template + backpack + crafting table → the same backpack, contents and slots kept, tooltip line "Crafting Grid" (grey). The empty base slot shows a backpack ghost icon. Again with the upgraded backpack: no result, nothing taken. Recipe viewers (if installed) show the recipe.
- **Screen** (worn, then placed): a panel on the left with a 3×3 grid, an arrow and the result. Vanilla recipes work (log → planks, sticks, a chest); shift-click on the result crafts as much as fits into the inventory. Without the upgrade: no panel.
- **Closing** with items left in the grid: they go back to the inventory (inventory full: at the player's feet). Nothing ends up in the backpack.
- **Taken off or broken while crafting**: the screen closes, the grid goes back to the inventory. Two players on a placed backpack: each has their own grid.
- **Persistence**: the upgrade stays after placing and breaking the backpack, after death, after reloading the world.

## Upgrades: extra rows and ender pocket (2026-12-12)
Seen in a screenshot on Fabric (`all_upgrades_seven_rows`). To check **on both loaders**:
- **Extra rows**: smithing table, template + backpack + chest, four times: tooltip "Extra Rows I" to "IV", the screen grows by a row each time (27 → 63 slots); a fifth chest gives nothing. Contents stay in place. The screen fits at your usual GUI scale (try a smaller window too).
- **Rows follow the backpack**: fill the last row, then wear it, place it, pick it up, break it, die with it: nothing lost. A hopper under a placed 7-row backpack empties every row.
- **Ender pocket** (tabs, 2026-12-13, screenshot `ender_tab`): template + backpack + ender chest. Two tabs on the left, under the crafting panel (backpack, ender chest); the ender chest tab shows your ender chest in the same window, title "Ender Chest", sound heard by a second player; shift-click moves between inventory and ender chest; back to the backpack tab: everything is there. On a placed backpack, a second player sees **their own** ender chest.
- **Crafting tab** (screenshot `crafting_grid_hidden`): the crafting table tab on the left hides the panel and shows it again; the choice stays when reopening the backpack; items left in a hidden grid come back to the inventory on close.
- **Tooltip** (screenshots `upgrade_tooltip`, `upgrade_tooltip_details`): slots used, upgrades in colour, "Hold Shift for details", with Shift the italic lines. Switch the game to French: everything in French.
- **All together**: crafting grid on the left, specialized slots on the right, 7 rows, tabs: nothing overlaps, at your usual GUI scale and in a small window.
- **Validated on Fabric on 2026-12-13**: the crafting and ender tabs work (left click), after the fix letting tabs answer any mouse button. The look is "very ugly": to redo with the final visuals.
- 2026-12-13, Lyphmeno on Fabric: the crafting grid works; the screen was "not pretty, not practical" (tabs added since); the old ender button did not open for him (not reproduced in the client test; replaced by the tab).

## Compass slot (2026-12-12)
**Validated on Fabric on 2026-12-12** (Lyphmeno: "la boussole fonctionne"): the slot and the corner display. Edge cases below still to go through. Already seen in screenshots on Fabric (`compass_in_the_corner`, `compass_and_spyglass_on_the_back`, `compass_and_spyglass_on_placed_backpacks`). To check **on both loaders**:
- **Screen**: a third slot under the lantern, with a round ghost icon. It takes a compass, a lodestone compass, a recovery compass; it refuses a clock. Shift-click puts a compass into it.
- **Corner display**: worn backpack with a compass: a small compass at the top left; its needle turns as you turn, like the compass in the hotbar. Lodestone compass: points to its lodestone. Recovery compass: points to your last death point. In the Nether or the End: the needle spins.
- **Hidden**: with F1, with F3, in spectator mode; backpack taken off or placed: it disappears at once; put back on: it comes back.
- **Corner option**: Escape › Lyph button › LyphBackpack › Compass corner: each of the four corners, nothing hidden under it (chat, effects, hotbar).
- **On and off**: right-click the compass in the screen: it stays in its slot, gets dimmed, the display disappears; again: it comes back. Sound (lodestone compass lock, lower when off) heard by a second player nearby, once each: **does it suit you?** A left click still takes the compass out; putting one back: it comes in switched on. Switched off, it stays off after taking the backpack off and on, placing and picking it up, reloading the world.
- **On the backpack**: the compass is on the front pocket, worn (F5, from behind) and placed; on a placed backpack, its needle points to the spawn like an item frame's compass. Another player sees it on your back.
- **Death**: the backpack drops with its compass.

## The spyglass on the backpack (2026-12-12)
Not seen in game yet. To check **on both loaders**:
- **On the backpack**: with a spyglass and a lantern in its slots, third person (F5) from behind and in profile: the spyglass stands upright against one side, the lantern hangs on the other; neither goes through the backpack. Placed backpack: the spyglass shows on its side too.
- **While zooming** (F5, hold C): the spyglass leaves the backpack and is held to the eye, main arm raised, like a vanilla spyglass; released, it goes back onto the backpack. With an item in the main hand (a sword): the spyglass takes its place at the eye during the zoom.
- **Another player** (server with two clients) sees the same, arm raised and spyglass at the eye.
- **First person**: unchanged, no spyglass in the hand.

## Lantern on and off, and swinging (2026-12-11)
Already seen in CI on Fabric (screenshots `lantern_off_at_night`, `lantern_off_by_day`, `lantern_swinging_while_walking`). To check **on both loaders**:
- **Switching**: in the backpack screen, right-click the lantern with nothing in the cursor: it stays in its slot, gets dimmed there, and the blown-out candle sound plays; right-click again: flint and steel, back to normal. A left click still takes it out. Taking it out and putting a lantern back: it comes in lit.
- **Look**: on the worn and the placed backpack, a switched-off lantern is clearly darker, by day as at night; a lit one glows at night.
- **Light**: placed backpack with a switched-off lantern: no light; switched on again: light comes back. With LambDynamicLights: the worn backpack stops lighting up when its lantern is off.
- **Sounds for others**: a second player next to you hears the switch sounds, once each.
- **Kept**: switch it off, take the backpack off and put it back on, place it and pick it up, quit and reload the world: it stays off.
- **Swinging** (third person, F5, and seen by another player): setting off, the lantern swings back; stopping, it swings forward then settles; walking and running, it sways with each step; turning sharply or strafing, it swings sideways. It never goes through the backpack in a way that looks wrong. If it swings **towards** the direction of motion when setting off, the direction is inverted: tell me.
- Through a LyphPortals portal or a `/tp`: no wild swing on arrival.
