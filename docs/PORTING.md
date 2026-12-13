# Porting to a new Minecraft version

## Procedure
1. Update `gradle.properties`: `minecraft_version`, `minecraft_version_range`, `neo_form_version`, then Fabric (https://fabricmc.net/develop) and NeoForge (https://projects.neoforged.net/neoforged/neoforge), and Loom and ModDevGradle if needed.
2. `./gradlew build`: fix the compile errors following the inventory below, `common` first, then each loader.
3. Check each mixin (COMPATIBILITY.md) in the new sources.
4. Go through IN_GAME_TESTING.md again on both loaders, and the slot mods of COMPATIBILITY.md.
5. Note in `DECISIONS.md` what changed.

## Pending
- **26.4**: released on 2026-12-08; to do as soon as NeoForge publishes a 26.4 version (Fabric API already follows it).

## Inventory of contact points with Minecraft and the loaders
| Class or method | Module | Used by | Why |
|---|---|---|---|
| `net.fabricmc.api.ModInitializer` | fabric | `LyphBackpackFabric` | Fabric entry point |
| `net.neoforged.fml.common.Mod` | neoforge | `LyphBackpackNeoForge`, `LyphBackpackNeoForgeClient` | NeoForge entry points |
| `DataComponents.CONTAINER`, `ItemContainerContents`, `ItemUtils.onContainerDestroyed` | common | `BackpackItem` | Contents in the item, emptied if the item is destroyed |
| `Item#canFitInsideContainerItems` | common | `BackpackItem`, `BackpackStorage` | No backpack in a portable container |
| `AbstractContainerMenu` (`addSlot`, `addStandardInventorySlots`, `moveItemStackTo`) | common | `BackpackMenu` | Backpack screen |
| `AbstractContainerScreen#extractBackground`, `GuiGraphicsExtractor#blit`, `RenderPipelines.GUI_TEXTURED` | common | `BackpackScreen` | Drawing the screen (26.x rendering API) |
| `BaseContainerBlockEntity` (`collectComponents`, `preRemoveSideEffects`), `ContainerHelper` | common | `BackpackBlockEntity` | Contents of the placed backpack |
| `BaseEntityBlock`, `SimpleWaterloggedBlock`, `Shapes.rotateHorizontal`, `updateShape` (8 parameters), `useWithoutItem`, `playerWillDestroy` | common | `BackpackBlock` | Placed backpack |
| Loot table `minecraft:copy_components` (`modifier` field) | common (data) | `loot_table/blocks/backpack.json` | Item keeps its contents |
| `fabricApi.configureTests`, `net.fabricmc.fabric.api.gametest.v1.GameTest`, `GameTestHelper#makeMockServerPlayerInLevel` (deprecated, to replace if it disappears) | fabric (tests) | `PlacedBackpackGameTest` | GameTests |
| Fabric `AttachmentRegistry` (`persistent`, `copyOnDeath`, `syncWith`) / NeoForge `AttachmentType.builder` (`serialize`, `copyOnDeath`, `sync`) | fabric / neoforge | `*WornBackpackStorage` | Worn backpack |
| Fabric `PayloadTypeRegistry.serverboundPlay`, `ServerPlayNetworking`, `ClientPlayNetworking` / NeoForge `RegisterPayloadHandlersEvent`, `ClientPacketDistributor` | fabric / neoforge | entry points | Backpack key, start and end of the zoom (sounds) |
| `Level#playSound(Entity, double, double, double, SoundEvent, SoundSource, float, float)` (excludes the given entity) | common `worn/WornZoom` | server | Zoom sounds for the other players |
| `KeyMapping` (`Category`, `InputConstants.Type.KEYBOARD`), `Minecraft#gui.screen()` | common (client) | `BackpackKeys` | B key (in 26.x, the open screen is read through `gui.screen()`) |
| Fabric `KeyMappingHelper`, `ClientTickEvents` / NeoForge `RegisterKeyMappingsEvent`, `ClientTickEvent.Post` | fabric / neoforge | client entry points | B key |
| Fabric `ServerLivingEntityEvents.AFTER_DEATH` / NeoForge `LivingDropsEvent`; `GameRules.KEEP_INVENTORY` | fabric / neoforge / common | `WornBackpackActions#takeDeathDrop` | Death |
| `RenderLayer#submit`, `AvatarRenderState` (`id`, `chestEquipment`, `isInvisible`, `showCape`), `HumanoidModel#body`, `BlockModelResolver`, `BlockModelRenderState#submit`, `BlockDisplayContext.create()` | common (client) | `BackpackLayer`, `WornBackpackRendering` | Rendering on the back (26.x extract/submit API) |
| Fabric `LivingEntityRenderLayerRegistrationCallback`, `LivingEntityFeatureRenderEvents.ALLOW_CAPE_RENDER` / NeoForge `EntityRenderersEvent.AddLayers`, `RegisterRenderStateModifiersEvent#registerAvatarEntityModifier` | fabric / neoforge | client entry points | Layer and cape |
| Fabric `FabricClientGameTest`, `ClientGameTestContext` | fabric (tests) | `BackpackScreenshotClientGameTest` | Screenshots |
| `Camera#calculateFov(float)` (private) | common (mixin) | `CameraMixin` | Zoom |
| `MouseHandler#onScroll(long, double, double)`, `MouseHandler#turnPlayer(double)` → `LocalPlayer#turn(DD)V` | fabric (mixin) | `MouseHandlerMixin` | Zoom wheel and sensitivity |
| NeoForge `CalculatePlayerTurnEvent`, `InputEvent.MouseScrollingEvent`; vanilla sensitivity formula `(0.6 s + 0.2)³` | neoforge / core | `LyphBackpackNeoForgeClient`, `ZoomMath` | Zoom |
| `LocalPlayer#isScoping`, `SoundEvents.SPYGLASS_USE` / `SPYGLASS_STOP_USING`, `SimpleSoundInstance.forUI` | common (client) | `SpyglassZoom` | Zoom suspended during the vanilla spyglass; sounds |
| `DataComponentType.builder()` (`persistent`, `networkSynchronized`), `BlockEntity#applyImplicitComponents` / `collectImplicitComponents`, `ValueOutput#store` / `ValueInput#read` | common | `BackpackAttachments`, `BackpackBlockEntity` | Specialized slots component |
| `AvatarRenderer#extractRenderState`, `HumanoidModel.ArmPose.SPYGLASS`, `AvatarRenderState#heldOnHead`, `ItemModelResolver#updateForLiving` / `updateForTopItem`, `ItemDisplayContext.NONE`, `Minecraft#getItemModelResolver` | common (client), fabric (mixin), neoforge (render state modifier) | `AvatarRendererMixin`, `SpyglassAtEye`, `SpyglassModels` | Spyglass on the backpack and at the eye |
| Fabric `HudElementRegistry.addLast` / NeoForge `RegisterGuiLayersEvent#registerAboveAll`; `GuiGraphicsExtractor#item(LivingEntity, ItemStack, int, int, int)`, `Hud#isHidden`, `Hud#getDebugOverlay().showDebugScreen()` | fabric / neoforge / common (client) | `CompassHud` | Compass in a corner of the screen |
| `ItemOwner` (`level`, `position`, `getVisualRotationYInDegrees`, `asLivingEntity`), `ItemModelResolver#updateForTopItem` | common (client) | `CompassModels` | Compass on the backpack, needle like an item frame's |
| NeoForge `RegisterRenderStateModifiersEvent#registerAvatarEntityModifier` | neoforge | `LyphBackpackNeoForgeClient` | Cape hidden, spyglass at the eye |
| `SoundEvents.LODESTONE_COMPASS_LOCK` | common | `BackpackMenu` | Compass switched on and off |
| `BlockBehaviour.Properties#lightLevel`, `IntegerProperty`, `BlockStateProperties.HANGING` | common | `BackpackBlock(s)`, `LanternModels` | Light of the placed backpack, hanging lantern |
| `BlockEntityRenderer` (`createRenderState`, `extractRenderState`, `submit`), `PoseStack#rotateDegrees`; Fabric `BlockEntityRenderers.register` / NeoForge `RegisterRenderers` | common / loaders | `BackpackBlockEntityRenderer` | Lantern of the placed backpack |
| `Slot#getNoItemIcon`, `AbstractContainerScreen#hasClickedOutside`; sprites `textures/gui/sprites/container/slot/*` | common | `AttachmentSlot`, `BackpackScreen` | Specialized slots panel |
| LambDynamicLights `EntityLuminance`, `EntityLuminance.Type.registerSimple`, `DynamicLightsInitializer` | common (compat) | `compat.dynamiclights` | Light of the worn lantern |
| `AbstractContainerMenu#clicked(int, int, ContainerInput, Player)`, `ContainerInput.PICKUP`, `DataSlot`, `GuiGraphicsExtractor#fill`, `AbstractContainerScreen#extractLabels` | common | `BackpackMenu`, `BackpackScreen` | Lantern on/off by right-click, dimmed slot |
| `DataComponentType<Unit>` (`Unit.CODEC`, `StreamCodec.unit`), `ValueInput#getBooleanOr`, `ValueOutput#putBoolean` | common | `BackpackAttachments`, `BackpackBlockEntity` | Lantern on/off state |
| `LightCoordsUtil` (`pack`, `block`, `sky`), `PoseStack#rotateDegrees`; render state fields `x`, `z`, `bodyRot`, `walkAnimationPos`, `walkAnimationSpeed` | common (client) | `LanternModels`, `BackpackLayer` | Glowing or dimmed lantern, swinging |
| `SoundEvents.CANDLE_EXTINGUISH`, `FLINTANDSTEEL_USE`, `Level#playSound(Entity, …)` | common | `BackpackMenu` | Lantern on/off sounds |
| `new MenuType<>(…, FeatureFlags.VANILLA_SET)` | fabric, neoforge | loader entry points | Constructor private in vanilla, opened by both loaders |
| `MenuScreens.register` / `RegisterMenuScreensEvent` | fabric / neoforge | client entry points | Backpack screen |
| `CreativeModeTabEvents` / `BuildCreativeModeTabContentsEvent` | fabric / neoforge | entry points | Creative tab |
| `SimpleSmithingRecipe`, `SmithingRecipeInput`, `RecipeSerializer(MapCodec, StreamCodec)`, `PlacementInfo`, `Registries.RECIPE_SERIALIZER` | common, fabric, neoforge | `BackpackUpgradeRecipe`, entry points | Upgrade recipe at the smithing table |
| `MenuType` per size, `AbstractContainerMenu#clickMenuButton`, `MultiPlayerGameMode#handleInventoryButtonClick` | common | `BackpackMenus`, `BackpackMenu`, `BackpackScreen` | Extra rows; tabs |
| `Player#getEnderChestInventory`, `SoundEvents.ENDER_CHEST_OPEN`/`CLOSE`, `enchantment.level.N` keys | common | `BackpackMenu`, `BackpackUpgrade` | Ender chest tab; upgrade levels in the tooltip |
| Sprites `recipe_book/tab`, `recipe_book/tab_selected`; `GuiGraphicsExtractor#blitSprite`, `#text`, `#setTooltipForNextFrame`; `MouseButtonEvent` | common (client) | `BackpackScreen` | Side tabs |
| `Minecraft#hasShiftDown`, `TextColor.fromRgb` | fabric, neoforge (client); common | client entry points, `UpgradeTooltip` | Tooltip details on Shift; colours |
| `SmithingTemplateItem` (public constructor: tooltip texts, ghost icons) | common | `BackpackItems` | Upgrade template |
| `Item#appendHoverText` (with `TooltipDisplay`) | common | `BackpackItem` | Upgrade lines in the tooltip |
| `TransientCraftingContainer`, `ResultContainer`, `ResultSlot`, `RecipeCraftingHolder#setRecipeUsed`, `ClientboundContainerSetSlotPacket`, `AbstractContainerMenu#clearContainer`, `Slot#isActive` | common | `BackpackMenu` | Crafting grid, done like vanilla's `CraftingMenu#slotChangedCraftingGrid` (protected there) |
