# Compatibilité avec les autres mods

Règles : Lyphmods/handbook, ENGINEERING.md (API du loader avant les mixins, jamais `@Overwrite`, MixinExtras plutôt que `@Redirect`, `compat/` isolé, dépendances de compilation seulement).

## Nos mixins
| Mixin | Loader | Cible | Type | Pourquoi aucune API ne convient | Risque de conflit |
|---|---|---|---|---|---|

_(Aucun pour l'instant. Probable à l'étape 9 : ajout d'une case « dos » dans l'écran d'inventaire.)_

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

## Mods cibles
| Mod | Version testée | État | Notes |
|---|---|---|---|
| Sodium | | Non testé | Rendu du sac sur le dos |
| Iris + Bliss | | Non testé | Rendu du sac sur le dos |
| ImmediatelyFast | | Non testé | |
| Entity Culling | | Non testé | |
| Lithium | | Non testé | Entonnoirs sur le sac posé |
