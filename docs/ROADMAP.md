# Feuille de route

Chaque étape se termine par une CI verte sur les deux loaders et une vérification en jeu par Lyphmeno (IN_GAME_TESTING.md). Comportement attendu : [SPEC.md](SPEC.md).

## Étape en cours : 0. Mise en place
- [x] Dépôt multiloader (`common/`, `fabric/`, `neoforge/`), Minecraft 26.3
- [x] CI : un job par loader, commit-lint
- [x] Docs de départ et spécification
- [x] Réponses aux questions ouvertes de la spécification
- [ ] Vérification en jeu : le mod se charge sur les deux loaders

## Étapes suivantes
1. **Le sac comme objet** : objet, composant de contenu, de niveau et de sac de couchage, écran de 27 cases + case du sac de couchage, objet sac de couchage (16 couleurs), deux recettes provisoires du sac (avec et sans) (ouvert en jeu par une commande de test le temps des étapes 2 et 3), règles « ce qui ne rentre pas » dans `core` avec tests. GameTests serveur sur les deux loaders.
2. **Le sac posé** : bloc et entité de bloc, poser, ouvrir à plusieurs, reprendre, casser et explosion (objet intact), entonnoirs et comparateurs, destruction de l'objet au sol (contenu qui tombe).
3. **Le sac porté** : abstraction `platform` (attachement, réseau, touches), mettre, retirer, ouvrir avec B, mort et keepInventory, fermeture des écrans devenus invalides.
4. **Le rendu sur le dos** : couche de rendu du joueur, décalage avec plastron, invisibilité, cape cachée ; synchronisation de l'aspect seulement.
5. **Le sac de couchage** : déroulé, sommeil avec les règles du lit, sans point de réapparition, réenroulement, dimensions interdites, bloc orphelin.
6. **Mods d'emplacements** (`compat/`) : Trinkets Updated (deux loaders) et Curios (NeoForge) ; Accessories à son passage en 26.x.
7. **Améliorations** : thème et recettes avec le design ; niveaux 36 → 54 cases.
8. **Visuels définitifs** (design de Lyphmeno et de sa compagne).
9. **Case « dos » dans l'écran d'inventaire**, sans mod d'emplacements (tout à la fin).

## Dette technique
_(Rien pour l'instant.)_
