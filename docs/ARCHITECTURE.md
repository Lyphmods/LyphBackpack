# Architecture

Organisation multiloader (handbook, ENGINEERING.md ; DECISIONS.md, « Organisation des modules »).

```
build-logic/   plugins Gradle partagés : lyph-common (Java, jar, métadonnées), lyph-loader (compile common dans le jar du loader)
common/        Minecraft vanilla (NeoForm), aucun import de loader
  core/        Java pur, testé par JUnit (CoreIsolationTest vérifie l'absence d'import Minecraft ou loader)
  platform/    `Registrar` : enregistrer dans un registre à la manière du loader
  worn/        sac porté : stockage (interface implémentée par chaque loader), actions, contenu ouvert
  client/      code client uniquement (rendu, écrans, touches)
  attachment/  emplacements spécialisés (longue-vue, lanterne)
  mixin/       mixins communs aux deux loaders (CameraMixin)
  compat/      intégrations chargées seulement si le mod visé est là (LambDynamicLights ; mods d'emplacements à l'étape 6)
fabric/        point d'entrée Fabric, implémentations Fabric de platform/
neoforge/      point d'entrée NeoForge, implémentations NeoForge de platform/
```

## Classes
| Classe | Module | Responsabilité |
|---|---|---|
| `LyphBackpack` | common | Identifiant du mod, journal, `init()` appelé par chaque loader |
| `LyphBackpackFabric` | fabric | Point d'entrée Fabric (`ModInitializer`) |
| `LyphBackpackNeoForge` | neoforge | Point d'entrée NeoForge (`@Mod`) |
| `CoreIsolationTest` | common (test) | Garde-fou : `core` reste en Java pur |
| `platform.Registrar` | common | Enregistrer une valeur dans un registre, à la manière de chaque loader |
| `item.BackpackItem` | common | L'objet : refusé dans les conteneurs portables, contenu qui tombe s'il est détruit |
| `item.BackpackItems` | common | Enregistrement de l'objet, place dans l'onglet créatif |
| `inventory.BackpackStorage` | common | Ce qu'un sac accepte, taille (27 cases) |
| `inventory.BackpackSlot` | common | Case de la grille du sac, filtrée par `BackpackStorage` |
| `inventory.BackpackMenu` | common | Logique de l'écran : grille + inventaire, clic-maj comme un coffre |
| `inventory.BackpackMenus` | common | Type de menu, construit par le loader (constructeur privé en vanilla) |
| `client.BackpackScreen` | common (client) | Écran, fond de coffre provisoire |
| `LyphBackpackFabricClient` / `LyphBackpackNeoForgeClient` | fabric / neoforge | Entrées client : enregistrement de l'écran |
| `block.BackpackBlock` | common | Sac posé : poser, ouvrir, reprendre, casser (contenu toujours dans l'objet), eau, comparateur |
| `block.BackpackBlockEntity` | common | Contenu du sac posé ; passage objet ↔ bloc par le composant `minecraft:container` |
| `block.BackpackBlocks` | common | Enregistrement du bloc et du type d'entité de bloc |
| `worn.WornBackpackStorage` | common | Où le sac porté est gardé (implémenté par chaque loader) |
| `worn.WornBackpacks` | common | Point d'accès unique au sac porté (et, plus tard, aux mods d'emplacements) |
| `worn.WornBackpackActions` | common | Mettre, ouvrir, retirer, mort ; appliqué côté serveur |
| `worn.WornBackpackContainer` | common | Contenu du sac porté pendant que son écran est ouvert, écrit à chaque changement |
| `network.BackpackKeyPayload` | common | Message client → serveur « touche du sac pressée » |
| `client.BackpackKeys` | common (client) | Touche B, envoyée à chaque tick client si aucun écran n'est ouvert |
| `FabricWornBackpackStorage` / `NeoForgeWornBackpackStorage` | fabric / neoforge | Attachements de données de chaque loader |
| `client.BackpackLayer` | common (client) | Le sac dessiné sur le dos (modèle du bloc), plastron, invisibilité |
| `client.WornBackpackRendering` | common (client) | Aspect du sac porté d'un joueur affiché, retrouvé par son identifiant ; cape cachée |
| `BackpackConfig` | common | Options de LyphBackpack dans LyphCore (zoom) |
| `attachment.BackpackAttachment` | common | Les sortes d'emplacements spécialisés (longue-vue, lanterne) et leur tag |
| `attachment.BackpackAttachments` | common | Composant `lyph_backpack:attachments`, lecture, lumière d'une lanterne |
| `attachment.AttachmentSlot`, `attachment.AttachmentContainer` | common | Case spécialisée de l'écran ; contenu des emplacements pendant que l'écran est ouvert |
| `core.ZoomMath` | common (Java pur) | Calcul du zoom : limites, molette, transition, sensibilité |
| `client.zoom.SpyglassZoom` | common (client) | État du zoom, appelé par les crochets de champ de vision, souris et molette |
| `client.LanternModels` | common (client) | Lanterne dessinée sur le côté du sac (porté et posé) |
| `client.BackpackBlockEntityRenderer` | common (client) | Lanterne du sac posé |
| `mixin.CameraMixin` | common (client, deux loaders) | Champ de vision zoomé |
| `fabric.mixin.MouseHandlerMixin` | fabric (client) | Molette et sensibilité pendant le zoom (NeoForge : événements) |
| `compat.dynamiclights.*` | common (client) | Compat LambDynamicLights : lumière de la lanterne portée |
| `PlacedBackpackGameTest`, `WornBackpackGameTest`, `AttachmentGameTest` | fabric (gametest) | GameTests du sac posé, du sac porté et des emplacements spécialisés |
| `BackpackScreenshotClientGameTest` | fabric (gametest) | Test client : captures du sac porté et posé (`screenshots.yml`) |

## Prévu (d'après SPEC.md)
- `core` : règles d'admission d'un objet dans un sac, niveaux et taille d'inventaire, place nécessaire au sac de couchage, choix de la destination d'un sac retiré (main, inventaire, sol).
- Données : composant de contenu (liste d'objets + niveau), synchronisé seulement en aspect vers les autres joueurs.
- Le sac porté est lu par une seule interface (`WornBackpack`) : case d'un mod d'emplacements si présent, sinon attachement du joueur.
