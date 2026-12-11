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

## Fait : 3. Le sac porté (2026-12-09)
- [x] Stockage sur le joueur par les attachements de données de chaque loader (`WornBackpackStorage`), aspect sans contenu synchronisé aux autres joueurs
- [x] Mettre : clic droit sac en main (échange avec le sac déjà porté) ; reprendre un sac posé le met sur le dos s'il est libre
- [x] Touche B : ouvrir ; accroupi + B : retirer (main vide, sinon inventaire, sinon au sol)
- [x] Mort sans keepInventory : le sac tombe avec son contenu (sur NeoForge par la liste des butins de mort, pour les mods de tombe) ; avec keepInventory : gardé
- [x] Écran du sac porté fermé dès que le sac quitte le dos (pas de duplication)
- [x] GameTests : mettre et échanger, ouvrir et enregistrer, retirer et fermer l'écran, mort

## Fait : 4. Le rendu sur le dos (2026-12-09)
- [x] Couche de rendu du joueur (`BackpackLayer`) : le modèle du sac posé, collé au dos, suit le corps (accroupi, nage)
- [x] Un pixel plus loin avec un plastron ; rien sur un joueur invisible ; cape cachée
- [x] Sans mixin : enregistrement de couche et cape par les API des deux loaders
- [x] Captures d'écran en CI (`screenshots.yml`, test client Fabric) : de dos, de face, de côté, avec plastron, accroupi, sac posé

## Fait : emplacements spécialisés (2026-12-11, SPEC.md §12 à §14)
- [x] LyphCore 0.1.0 embarqué ; options du zoom dans le menu Lyph
- [x] Emplacements : composant `lyph_backpack:attachments`, panneau à droite de l'écran avec icônes fantômes, sac porté et posé, entonnoirs exclus, GameTests (5)
- [x] Zoom : touche C maintenue, molette (×1,5 à ×20), sensibilité, transition fluide ; calcul dans `core` (tests JUnit) ; mixin de caméra sur les deux loaders, souris et molette par événements (NeoForge) ou mixins (Fabric)
- [x] Lanterne : pend sur le sac porté et posé ; vraie lumière de bloc pour le sac posé ; compat LambDynamicLights pour le sac porté
- [x] Captures d'écran (Fabric) : lanternes, zoom

## Étapes suivantes
5. **Compat LyphSleepingBag** (API version 1, SPEC.md §5) : case dédiée (`isSleepingBag`), rendu sur le sac (`color`, caché si `isInSleepingBag`), touche pour dormir (`trySleep`), `rollUp` si le sac quitte le dos ou le sac de couchage sa case pendant le sommeil, recette conditionnelle, dépendance optionnelle déclarée aux deux loaders.
   - **Arrivée du jar `api`** : tranchée par le handbook (2026-12-10) : par le dépôt Maven Lyph (`Lyphmods/maven`), comme LyphCore, dès que LyphSleepingBag l'y publie. Les options ci-dessous sont caduques.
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
