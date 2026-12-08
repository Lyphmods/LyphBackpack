# Décisions

Une entrée par décision : date, titre, ce qui est décidé, pourquoi, ce qui a été écarté. Ce qui est décidé ici ne change pas sans accord explicite de Lyphmeno. Les décisions communes à tous les mods sont dans Lyphmods/handbook.

## 2026-12-08 — Fabric + NeoForge, Minecraft 26.3, Java 25
Règle commune Lyph (handbook, ENGINEERING.md) : deux loaders dès le départ, organisation multiloader (Fabric Loom, ModDevGradle), sans Architectury.
Version : Lyphmeno veut la dernière version stable. Minecraft 26.4 sort le 2026-12-08, mais NeoForge ne publie encore que pour 26.3 (26.3.0.119) ; Fabric API suit déjà 26.4. On part donc sur **26.3**, la dernière version stable disponible sur les deux loaders, et on porte vers 26.4 dès que NeoForge le publie (PORTING.md).

## 2026-12-08 — Organisation des modules
- `common/` compile contre Minecraft vanilla (NeoForm, noms officiels : depuis 26.1 le jeu n'est plus obfusqué) ; ses sources sont compilées dans le jar de chaque loader, il n'est jamais publié seul (modèle de jaredlll08/MultiLoader-Template, CC0).
- `core` est un **package** de `common`, pas un module : la règle « Java pur » est vérifiée par un test (`CoreIsolationTest`) plutôt que par Gradle, pour garder trois modules simples.
- La séparation serveur/client du handbook (`src/main` / `src/client`) devient une séparation **par package** (`client/`) : ModDevGradle ne sépare pas les sources par environnement. Rien hors de `client/` ne référence une classe client ; les loaders n'appellent `client/` que depuis leur point d'entrée client.

## 2026-12-08 — Comportement de base (demande de Lyphmeno)
- Porté sur le dos, jamais à la place du plastron. Sans autre mod, stocké sur le joueur, affiché sur le dos, ouvert par une touche. Avec un mod d'emplacements, dans sa case « dos » (`compat/` isolé). La case « dos » dans l'écran d'inventaire vient tout à la fin.
- Posable comme un bloc, ouvrable posé.
- Taille d'un coffre au départ ; améliorations sur un thème propre, pas fer, diamant, netherite.
- Sac de couchage : dormir n'importe où, passer la nuit, sans changer le point de réapparition.

## 2026-12-08 — Contenu dans l'objet, pas de sac dans un sac
Le contenu vit dans un composant de données de l'objet, comme une boîte de Shulker : c'est le mécanisme vanilla, il suit l'objet partout sans registre global. Les objets refusés sont ceux que le jeu refuse déjà dans un conteneur portable (`canFitInsideContainerItems` : boîtes de Shulker, sacs), plus un tag de données pour les modpacks. Écarté : identifiant unique par sac avec contenu stocké dans le monde (plus de cas de désynchronisation, inutile ici).

## Ouvert
- Questions de SPEC.md (bas de page).
- Licence du mod (provisoirement « All Rights Reserved »).
