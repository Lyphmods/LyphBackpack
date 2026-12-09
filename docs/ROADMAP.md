# Feuille de route

Chaque étape se termine par une CI verte sur les deux loaders et une vérification en jeu par Lyphmeno (IN_GAME_TESTING.md). Comportement attendu : [SPEC.md](SPEC.md).

## Fait : 0. Mise en place
- [x] Dépôt multiloader (`common/`, `fabric/`, `neoforge/`), Minecraft 26.3
- [x] CI : un job par loader, démarrage d'un serveur dédié sur chacun, commit-lint
- [x] Docs de départ et spécification
- [x] Réponses aux questions ouvertes de la spécification
- [ ] Vérification en jeu : le mod se charge sur les deux loaders

## Fait : 1. Le sac comme objet (2026-12-09)
- [x] Objet `lyph_backpack:backpack` (pile de 1), contenu dans le composant vanilla `minecraft:container`
- [x] Règle « ce qui ne rentre pas » (`BackpackStorage`, tag `lyph_backpack:not_storable`) : pas de sac dans un sac, ni par une boîte de Shulker, ni par un bundle
- [x] Contenu qui tombe si l'objet au sol est détruit
- [x] Écran du sac (`BackpackMenu`, `BackpackScreen`, fond de coffre provisoire), ouvrable à partir de l'étape 2
- [x] Recette provisoire, onglet créatif « Outils et utilitaires », texture provisoire
- Pas de niveau ni de GameTests à cette étape (DECISIONS.md, 2026-12-09)

## Fait : 2. Le sac posé (2026-12-09)
- [x] Bloc `lyph_backpack:backpack` (orienté, immergeable, petite forme) et son entité de bloc
- [x] Poser accroupi, ouvrir à plusieurs, reprendre accroupi main vide (dans l'inventaire, sur le dos à l'étape 3)
- [x] Casser, exploser, pousser au piston : un seul objet tombe, avec son contenu (table de butin `copy_components`) ; en créatif aussi s'il n'est pas vide
- [x] Entonnoirs (même règle que l'écran) et comparateurs
- [x] GameTests serveur (Fabric) : poser et reprendre, clic droit simple sans poser, casse, entonnoirs, objet détruit

## Étapes suivantes
3. **Le sac porté** : abstraction `platform` (attachement, réseau, touches), mettre, retirer, ouvrir avec B, mort et keepInventory, fermeture des écrans devenus invalides.
4. **Le rendu sur le dos** : couche de rendu du joueur, décalage avec plastron, invisibilité, cape cachée ; synchronisation de l'aspect seulement.
5. **Compat LyphSleepingBag** (API version 1, SPEC.md §5) : case dédiée (`isSleepingBag`), rendu sur le sac (`color`, caché si `isInSleepingBag`), touche pour dormir (`trySleep`), `rollUp` si le sac quitte le dos ou le sac de couchage sa case pendant le sommeil, recette conditionnelle, dépendance optionnelle déclarée aux deux loaders.
   - **Décision ouverte, à prendre au début de l'étape** : comment le jar `api` de LyphSleepingBag arrive ici.
     - Copie dans `libs/`, versionnée dans le dépôt : le plus simple, marche hors ligne et en CI ; mise à jour à la main à chaque version de l'API.
     - Version GitHub de LyphSleepingBag, téléchargée par Gradle : pas de binaire dans le dépôt ; demande des versions publiées, et un jeton en CI tant que le dépôt est privé.
     - Maven de Modrinth (`maven.modrinth.com`) : la manière habituelle entre mods ; seulement une fois LyphSleepingBag publié sur Modrinth, qui sert le jar complet du mod et pas le jar `api` (compiler contre le jar complet en `compileOnly` reste possible).
   - À vérifier : une recette avec les conditions des deux loaders (`fabric:load_conditions` et `neoforge:conditions`) dans le même JSON de `common/`.
6. **Mods d'emplacements** (`compat/`) : Trinkets Updated (deux loaders) et Curios (NeoForge) ; Accessories à son passage en 26.x.
7. **Améliorations** : thème et recettes avec le design ; niveaux 36 → 54 cases.
8. **Visuels définitifs** (design de Lyphmeno et de sa compagne).
9. **Case « dos » dans l'écran d'inventaire**, sans mod d'emplacements (tout à la fin).

## Dette technique
_(Rien pour l'instant.)_
