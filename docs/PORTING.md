# Portage vers une nouvelle version de Minecraft

## Procédure
1. Mettre à jour `gradle.properties` : `minecraft_version`, `minecraft_version_range`, `neo_form_version`, puis Fabric (https://fabricmc.net/develop) et NeoForge (https://projects.neoforged.net/neoforged/neoforge), et au besoin Loom et ModDevGradle.
2. `./gradlew build` : corriger les erreurs de compilation en suivant l'inventaire ci-dessous, `common` d'abord, puis chaque loader.
3. Vérifier chaque mixin (COMPATIBILITY.md) dans les nouvelles sources.
4. Repasser IN_GAME_TESTING.md sur les deux loaders, et les mods d'emplacements de COMPATIBILITY.md.
5. Noter dans `DECISIONS.md` ce qui a changé.

## En attente
- **26.4** : sorti le 2026-12-08 ; à faire dès que NeoForge publie une version 26.4 (Fabric API la suit déjà).

## Inventaire des points de contact avec Minecraft et les loaders
| Classe ou méthode | Module | Utilisée par | Pourquoi |
|---|---|---|---|
| `net.fabricmc.api.ModInitializer` | fabric | `LyphBackpackFabric` | Point d'entrée Fabric |
| `net.neoforged.fml.common.Mod` | neoforge | `LyphBackpackNeoForge`, `LyphBackpackNeoForgeClient` | Points d'entrée NeoForge |
| `DataComponents.CONTAINER`, `ItemContainerContents`, `ItemUtils.onContainerDestroyed` | common | `BackpackItem` | Contenu dans l'objet, vidé si l'objet est détruit |
| `Item#canFitInsideContainerItems` | common | `BackpackItem`, `BackpackStorage` | Pas de sac dans un conteneur portable |
| `AbstractContainerMenu` (`addSlot`, `addStandardInventorySlots`, `moveItemStackTo`) | common | `BackpackMenu` | Écran du sac |
| `AbstractContainerScreen#extractBackground`, `GuiGraphicsExtractor#blit`, `RenderPipelines.GUI_TEXTURED` | common | `BackpackScreen` | Dessin de l'écran (API de rendu de 26.x) |
| `BaseContainerBlockEntity` (`collectComponents`, `preRemoveSideEffects`), `ContainerHelper` | common | `BackpackBlockEntity` | Contenu du sac posé |
| `BaseEntityBlock`, `SimpleWaterloggedBlock`, `Shapes.rotateHorizontal`, `updateShape` (8 paramètres), `useWithoutItem`, `playerWillDestroy` | common | `BackpackBlock` | Sac posé |
| Table de butin `minecraft:copy_components` (champ `modifier`) | common (données) | `loot_table/blocks/backpack.json` | Objet qui garde son contenu |
| `fabricApi.configureTests`, `net.fabricmc.fabric.api.gametest.v1.GameTest`, `GameTestHelper#makeMockServerPlayerInLevel` (déprécié, à remplacer s'il disparaît) | fabric (tests) | `PlacedBackpackGameTest` | GameTests |
| Fabric `AttachmentRegistry` (`persistent`, `copyOnDeath`, `syncWith`) / NeoForge `AttachmentType.builder` (`serialize`, `copyOnDeath`, `sync`) | fabric / neoforge | `*WornBackpackStorage` | Sac porté |
| Fabric `PayloadTypeRegistry.serverboundPlay`, `ServerPlayNetworking`, `ClientPlayNetworking` / NeoForge `RegisterPayloadHandlersEvent`, `ClientPacketDistributor` | fabric / neoforge | entrées | Touche du sac, début et fin du zoom (sons) |
| `Level#playSound(Entity, double, double, double, SoundEvent, SoundSource, float, float)` (exclut l'entité donnée) | common `worn/ZoomSounds` | serveur | Sons du zoom pour les autres joueurs |
| `KeyMapping` (`Category`, `InputConstants.Type.KEYBOARD`), `Minecraft#gui.screen()` | common (client) | `BackpackKeys` | Touche B (en 26.x, l'écran ouvert se lit par `gui.screen()`) |
| Fabric `KeyMappingHelper`, `ClientTickEvents` / NeoForge `RegisterKeyMappingsEvent`, `ClientTickEvent.Post` | fabric / neoforge | entrées client | Touche B |
| Fabric `ServerLivingEntityEvents.AFTER_DEATH` / NeoForge `LivingDropsEvent` ; `GameRules.KEEP_INVENTORY` | fabric / neoforge / common | `WornBackpackActions#takeDeathDrop` | Mort |
| `RenderLayer#submit`, `AvatarRenderState` (`id`, `chestEquipment`, `isInvisible`, `showCape`), `HumanoidModel#body`, `BlockModelResolver`, `BlockModelRenderState#submit`, `BlockDisplayContext.create()` | common (client) | `BackpackLayer`, `WornBackpackRendering` | Rendu sur le dos (API d'extraction/soumission de 26.x) |
| Fabric `LivingEntityRenderLayerRegistrationCallback`, `LivingEntityFeatureRenderEvents.ALLOW_CAPE_RENDER` / NeoForge `EntityRenderersEvent.AddLayers`, `RegisterRenderStateModifiersEvent#registerAvatarEntityModifier` | fabric / neoforge | entrées client | Couche et cape |
| Fabric `FabricClientGameTest`, `ClientGameTestContext` | fabric (tests) | `BackpackScreenshotClientGameTest` | Captures |
| `Camera#calculateFov(float)` (privée) | common (mixin) | `CameraMixin` | Zoom |
| `MouseHandler#onScroll(long, double, double)`, `MouseHandler#turnPlayer(double)` → `LocalPlayer#turn(DD)V` | fabric (mixin) | `MouseHandlerMixin` | Molette et sensibilité du zoom |
| NeoForge `CalculatePlayerTurnEvent`, `InputEvent.MouseScrollingEvent` ; formule de sensibilité vanilla `(0.6 s + 0.2)³` | neoforge / core | `LyphBackpackNeoForgeClient`, `ZoomMath` | Zoom |
| `LocalPlayer#isScoping`, `SoundEvents.SPYGLASS_USE` / `SPYGLASS_STOP_USING`, `SimpleSoundInstance.forUI` | common (client) | `SpyglassZoom` | Zoom suspendu pendant la longue-vue vanilla ; sons |
| `DataComponentType.builder()` (`persistent`, `networkSynchronized`), `BlockEntity#applyImplicitComponents` / `collectImplicitComponents`, `ValueOutput#store` / `ValueInput#read` | common | `BackpackAttachments`, `BackpackBlockEntity` | Composant des emplacements |
| `BlockBehaviour.Properties#lightLevel`, `IntegerProperty`, `BlockStateProperties.HANGING` | common | `BackpackBlock(s)`, `LanternModels` | Lumière du sac posé, lanterne pendue |
| `BlockEntityRenderer` (`createRenderState`, `extractRenderState`, `submit`), `PoseStack#rotateDegrees` ; Fabric `BlockEntityRenderers.register` / NeoForge `RegisterRenderers` | common / loaders | `BackpackBlockEntityRenderer` | Lanterne du sac posé |
| `Slot#getNoItemIcon`, `AbstractContainerScreen#hasClickedOutside` ; sprites `textures/gui/sprites/container/slot/*` | common | `AttachmentSlot`, `BackpackScreen` | Panneau des emplacements |
| LambDynamicLights `EntityLuminance`, `EntityLuminance.Type.registerSimple`, `DynamicLightsInitializer` | common (compat) | `compat.dynamiclights` | Lumière de la lanterne portée |
| `new MenuType<>(…, FeatureFlags.VANILLA_SET)` | fabric, neoforge | entrées des loaders | Constructeur privé en vanilla, ouvert par les deux loaders |
| `MenuScreens.register` / `RegisterMenuScreensEvent` | fabric / neoforge | entrées client | Écran du sac |
| `CreativeModeTabEvents` / `BuildCreativeModeTabContentsEvent` | fabric / neoforge | entrées | Onglet créatif |
