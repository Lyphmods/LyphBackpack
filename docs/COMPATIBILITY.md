# Compatibility with other mods

Rules: Lyphmods/handbook, ENGINEERING.md (loader API before mixins, never `@Overwrite`, MixinExtras rather than `@Redirect`, isolated `compat/`, compile-only dependencies).

## Our mixins
| Mixin | Loader | Target | Type | Why no API fits | Conflict risk |
|---|---|---|---|---|---|
| `CameraMixin` | both (client) | `Camera#calculateFov(float)` | `@Inject` at `RETURN`, return value divided by the zoom | Fabric has no field of view event; NeoForge's event (`ViewportEvent.ComputeFov`) also fires for the hand's field of view, which must not zoom | Low: another zoom (Zoomify, OkZoomer, Logical Zoom) touching the same return stacks with ours; both only activate on their key |
| `MouseHandlerMixin#scrollZoom` | Fabric (client) | `MouseHandler#onScroll(long, double, double)` | `@Inject` at head, cancellable | Fabric has no wheel event outside screens (NeoForge: `InputEvent.MouseScrollingEvent`) | Low: only cancels the wheel during our zoom; a mod using it at the same moment doesn't receive it |
| `MouseHandlerMixin#slowTurnWhileZooming` | Fabric (client) | `MouseHandler#turnPlayer(double)`, call to `LocalPlayer#turn(DD)V` | `@WrapOperation` (MixinExtras) | Fabric has no sensitivity event (NeoForge: `CalculatePlayerTurnEvent`) | Low: chainable with other `@WrapOperation`s; factor 1 outside the zoom |
| `AvatarRendererMixin` | Fabric (client) | `AvatarRenderer#extractRenderState(Avatar, AvatarRenderState, float)` | `@Inject` at `TAIL` | The arm pose is read from the render state before any layer runs, and Fabric has no event once a player's render state is extracted (NeoForge: `RegisterRenderStateModifiersEvent`) | Low: only changes a zooming player's main arm and hand item; a mod that also poses the arms after extraction could override us or be overridden |

What could still need a mixin: step 9 (a "back" slot in the inventory screen).

## Slot mods ("back" slot)
All three are supported, each in its own `compat/` (DECISIONS.md). Order if several are present: Accessories, Curios, Trinkets Updated. State checked on 2026-12-08 on Modrinth:

| Mod | Fabric | NeoForge | Minecraft 26.x | Notes |
|---|---|---|---|---|
| **Trinkets Updated** (fork of Trinkets) | Yes | Yes | 26.3 (4.2.1) | The only one covering both loaders in 26.3, with the same API on both |
| **Curios** | No | Yes | 26.3 (17.0.0-beta) | The standard of NeoForge modpacks |
| **Accessories** (Wisp Forest) | Yes | Yes | No (latest: 1.21.10) | Designed for both loaders, with Curios and Trinkets compatibility layers; to revisit if it moves to 26.x |
| Trinkets (original) | Yes | No | No (latest: 1.21.1) | Abandoned |

## Lyph mods
| Mod | Dependency | What the compat adds |
|---|---|---|
| LyphSleepingBag | Optional (`suggests` / `optional`), API version 1, `api` jar as `compileOnly` | Dedicated slot, rendering on the backpack, key to sleep, `rollUp`, conditional recipe (SPEC.md §5); a single class imports the API |

## Dynamic lights
| Mod | Loaders | Targeted version | What the compat does |
|---|---|---|---|
| LambDynamicLights | Fabric, NeoForge (client) | 4.13.1+26.3, API as `compileOnly` (non-transitive) | A player wearing a backpack with a lantern emits that lantern's light (type `lyph_backpack:worn_lantern`, file `assets/lyph_backpack/dynamiclights/entity/worn_lantern.json`), loaded by the `lambdynlights:initializer` entry point only if LambDynamicLights is there |

## Zoom
Zoom mods (Zoomify, OkZoomer, Logical Zoom): not tested. Our zoom only activates on its key, with a spyglass in the backpack; if two zooms are active together, they multiply.

## Target mods
| Mod | Tested version | State | Notes |
|---|---|---|---|
| Sodium | | Not tested | Backpack rendering on the back; light of the placed backpack (real block light) |
| Iris + Bliss | | Not tested | Backpack rendering on the back |
| ImmediatelyFast | | Not tested | |
| Entity Culling | | Not tested | |
| Lithium | | Not tested | Hoppers on the placed backpack |
