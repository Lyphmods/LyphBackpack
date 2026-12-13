# Architecture

Multiloader layout (handbook, ENGINEERING.md; DECISIONS.md, "Module layout").

```
build-logic/   shared Gradle plugins: lyph-common (Java, jar, metadata), lyph-loader (compiles common into the loader's jar)
common/        vanilla Minecraft (NeoForm), no loader import
  core/        pure Java, tested with JUnit (CoreIsolationTest checks there is no Minecraft or loader import)
  platform/    `Registrar`: register into a registry the loader's way
  worn/        worn backpack: storage (interface implemented by each loader), actions, open contents, zoom sounds
  client/      client-only code (rendering, screens, keys)
  attachment/  specialized slots (spyglass, lantern)
  mixin/       mixins shared by both loaders (CameraMixin)
  compat/      integrations loaded only if the target mod is there (LambDynamicLights; slot mods at step 6)
fabric/        Fabric entry point, Fabric implementations of platform/
neoforge/      NeoForge entry point, NeoForge implementations of platform/
```

## Classes
| Class | Module | Responsibility |
|---|---|---|
| `LyphBackpack` | common | Mod id, logger, `init()` called by each loader |
| `LyphBackpackFabric` | fabric | Fabric entry point (`ModInitializer`) |
| `LyphBackpackNeoForge` | neoforge | NeoForge entry point (`@Mod`) |
| `CoreIsolationTest` | common (test) | Safeguard: `core` stays pure Java |
| `platform.Registrar` | common | Register a value into a registry, each loader's way |
| `item.BackpackItem` | common | The item: refused in portable containers, contents drop if it is destroyed |
| `item.BackpackItems` | common | Item registration, place in the creative tab |
| `inventory.BackpackStorage` | common | What a backpack accepts, size (27 slots) |
| `inventory.BackpackSlot` | common | Slot of the backpack grid, filtered by `BackpackStorage` |
| `inventory.BackpackMenu` | common | Screen logic: grid + specialized slots + inventory, shift-click like a chest |
| `inventory.BackpackMenus` | common | Menu type, built by the loader (private constructor in vanilla) |
| `client.BackpackScreen` | common (client) | Screen, placeholder chest background, specialized slots panel |
| `LyphBackpackFabricClient` / `LyphBackpackNeoForgeClient` | fabric / neoforge | Client entry points: screen, keys, rendering, zoom hooks |
| `block.BackpackBlock` | common | Placed backpack: place, open, pick up, break (contents always in the item), water, comparator, lantern light |
| `block.BackpackBlockEntity` | common | Contents of the placed backpack; item ↔ block through the `minecraft:container` and `lyph_backpack:attachments` components |
| `block.BackpackBlocks` | common | Block and block entity type registration |
| `worn.WornBackpackStorage` | common | Where the worn backpack is kept (implemented by each loader) |
| `worn.WornBackpacks` | common | Single access point to the worn backpack (and, later, to slot mods) |
| `worn.WornBackpackActions` | common | Put on, open, take off, death; applied server-side |
| `worn.WornBackpackContainer` | common | Contents of the worn backpack while its screen is open, written on every change |
| `worn.WornZoom` | common | Server side of the zoom: records who zooms (synced attachment `zooming`) and plays the spyglass sounds to the other players |
| `network.BackpackKeyPayload` | common | Client → server message "backpack key pressed" |
| `network.ZoomPayload` | common | Client → server message "zoom started / stopped" (sounds, spyglass at the eye for others) |
| `client.BackpackKeys` | common (client) | B and C keys; B sent every client tick if no screen is open |
| `FabricWornBackpackStorage` / `NeoForgeWornBackpackStorage` | fabric / neoforge | Each loader's data attachments |
| `client.BackpackLayer` | common (client) | The backpack drawn on the back (block model), chestplate, invisibility |
| `client.WornBackpackRendering` | common (client) | Appearance of a shown player's worn backpack, found by its id; cape hidden |
| `BackpackConfig`, `HudCorner` | common | LyphBackpack's options in LyphCore (zoom, compass corner) |
| `attachment.BackpackAttachment` | common | The kinds of specialized slots (spyglass, lantern, compass), their tag, and whether they can be switched off |
| `attachment.BackpackAttachments` | common | `lyph_backpack:attachments` component and the switched-off markers, reading, a lantern's light |
| `attachment.AttachmentSlot`, `attachment.AttachmentContainer` | common | Specialized slot of the screen; slot contents and what is switched off while the screen is open |
| `core.ZoomMath` | common (pure Java) | Zoom maths: limits, wheel, transition, sensitivity |
| `core.LanternSwing` | common (pure Java) | The worn lantern's pendulum: swing angles from the wearer's velocity changes |
| `client.LanternSwings` | common (client) | One `LanternSwing` per player in view, fed with the positions drawn each frame |
| `client.zoom.SpyglassZoom` | common (client) | Zoom state, called by the field of view, mouse and wheel hooks |
| `client.LanternModels` | common (client) | Lantern drawn on the side of the backpack (worn and placed) |
| `client.SpyglassModels` | common (client) | Spyglass strapped on the side of the backpack (worn and placed) |
| `client.SpyglassAtEye` | common (client) | A zooming player's arm raised with the spyglass at the eye (render state, like a vanilla spyglass in use) |
| `client.CompassModels` | common (client) | Compass drawn on the front pocket of the backpack (worn and placed), needle pointing like an item frame's |
| `upgrade.BackpackUpgrade`, `upgrade.BackpackUpgrades` | common | Upgrades (SPEC.md §10, §16 to §18): one level component per upgrade, tooltip lines |
| `upgrade.UpgradeTooltip` | common | Backpack tooltip: slots used, upgrades in colour, details on Shift (hook set by each loader's client) |
| `upgrade.BackpackUpgradeRecipe` | common | Smithing recipe `lyph_backpack:backpack_upgrade`: template + backpack + material, refuses a backpack that already has the upgrade |
| `client.CompassHud` | common (client) | Compass of the worn backpack drawn in a corner of the screen (HUD element on each loader) |
| `client.BackpackBlockEntityRenderer` | common (client) | Lantern, spyglass and compass of the placed backpack |
| `mixin.CameraMixin` | common (client, both loaders) | Zoomed field of view |
| `fabric.mixin.MouseHandlerMixin` | fabric (client) | Wheel and sensitivity during the zoom (NeoForge: events) |
| `fabric.mixin.AvatarRendererMixin` | fabric (client) | Spyglass at the eye while zooming (NeoForge: render state modifier) |
| `compat.dynamiclights.*` | common (client) | LambDynamicLights compat: light of the worn lantern |
| `PlacedBackpackGameTest`, `WornBackpackGameTest`, `AttachmentGameTest`, `UpgradeGameTest` | fabric (gametest) | GameTests of the placed backpack, the worn backpack, the specialized slots and the upgrades |
| `BackpackScreenshotClientGameTest` | fabric (gametest) | Client test: screenshots of the worn and placed backpack (`screenshots.yml`) |

## Planned (from SPEC.md)
- `core`: rules for admitting an item into a backpack, levels and inventory size, room needed for the sleeping bag, choosing where a removed backpack goes (hand, inventory, ground).
- Data: a level component, synced only as appearance to other players.
- The worn backpack is read through a single interface (`WornBackpacks`): a slot mod's slot if present, otherwise the player's attachment.
