# Compatibilité avec les autres mods

Règles : Lyphmods/handbook, ENGINEERING.md (API du loader avant les mixins, jamais `@Overwrite`, MixinExtras plutôt que `@Redirect`, `compat/` isolé, dépendances de compilation seulement).

## Nos mixins
| Mixin | Loader | Cible | Type | Pourquoi aucune API ne convient | Risque de conflit |
|---|---|---|---|---|---|

| `CameraMixin` | les deux (client) | `Camera#calculateFov(float)` | `@Inject` au `RETURN`, valeur de retour divisée par le zoom | Fabric n'a pas d'événement de champ de vision ; l'événement de NeoForge (`ViewportEvent.ComputeFov`) est aussi déclenché pour le champ de vision de la main, qui ne doit pas zoomer | Faible : un autre zoom (Zoomify, OkZoomer, Logical Zoom) qui touche au même retour se cumule avec le nôtre ; les deux ne s'activent que sur leur touche |
| `MouseHandlerMixin#scrollZoom` | Fabric (client) | `MouseHandler#onScroll(long, double, double)` | `@Inject` en tête, annulable | Fabric n'a pas d'événement de molette hors écran (NeoForge : `InputEvent.MouseScrollingEvent`) | Faible : n'annule la molette que pendant notre zoom ; un mod qui l'utilise aussi au même moment ne la reçoit pas |
| `MouseHandlerMixin#slowTurnWhileZooming` | Fabric (client) | `MouseHandler#turnPlayer(double)`, appel à `LocalPlayer#turn(DD)V` | `@WrapOperation` (MixinExtras) | Fabric n'a pas d'événement de sensibilité (NeoForge : `CalculatePlayerTurnEvent`) | Faible : chaînable avec d'autres `@WrapOperation` ; facteur 1 hors zoom |

Ce qui pourrait encore demander un mixin : l'étape 9 (case « dos » dans l'écran d'inventaire).

## Mods d'emplacements (case « dos »)
Les trois sont soutenus, chacun dans son `compat/` (DECISIONS.md). Ordre si plusieurs sont présents : Accessories, Curios, Trinkets Updated. État vérifié le 2026-12-08 sur Modrinth :

| Mod | Fabric | NeoForge | Minecraft 26.x | Notes |
|---|---|---|---|---|
| **Trinkets Updated** (fork de Trinkets) | Oui | Oui | 26.3 (4.2.1) | Seul à couvrir les deux loaders en 26.3, avec la même API sur les deux |
| **Curios** | Non | Oui | 26.3 (17.0.0-beta) | Le standard des modpacks NeoForge |
| **Accessories** (Wisp Forest) | Oui | Oui | Non (dernière : 1.21.10) | Conçu pour les deux loaders, avec des couches de compatibilité Curios et Trinkets ; à reprendre s'il passe en 26.x |
| Trinkets (original) | Oui | Non | Non (dernière : 1.21.1) | Abandonné |

## Mods Lyph
| Mod | Dépendance | Ce que la compat ajoute |
|---|---|---|
| LyphSleepingBag | Optionnelle (`suggests` / `optional`), API version 1, jar `api` en `compileOnly` | Case dédiée, rendu sur le sac, touche pour dormir, `rollUp`, recette conditionnelle (SPEC.md §5) ; une seule classe importe l'API |

## Lumière dynamique
| Mod | Loaders | Version visée | Ce que la compat fait |
|---|---|---|---|
| LambDynamicLights | Fabric, NeoForge (client) | 4.13.1+26.3, API en `compileOnly` | Le joueur qui porte un sac avec une lanterne émet la lumière de cette lanterne (type `lyph_backpack:worn_lantern`, fichier `assets/lyph_backpack/dynamiclights/entity/worn_lantern.json`), chargé par le point d'entrée `lambdynlights:initializer` seulement si LambDynamicLights est là |

## Zoom
Mods de zoom (Zoomify, OkZoomer, Logical Zoom) : non testés. Notre zoom ne s'active que sur sa touche, avec une longue-vue dans le sac ; si deux zooms sont actifs ensemble, ils se multiplient.

## Mods cibles
| Mod | Version testée | État | Notes |
|---|---|---|---|
| Sodium | | Non testé | Rendu du sac sur le dos ; lumière du sac posé (vraie lumière de bloc) |
| Iris + Bliss | | Non testé | Rendu du sac sur le dos |
| ImmediatelyFast | | Non testé | |
| Entity Culling | | Non testé | |
| Lithium | | Non testé | Entonnoirs sur le sac posé |
