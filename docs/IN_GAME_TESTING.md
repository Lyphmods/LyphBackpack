# Tests en jeu

Ce que Lyphmeno doit vérifier lui-même, une section par fonctionnalité, **sur les deux loaders** : `./gradlew :fabric:runClient` et `./gradlew :neoforge:runClient`.

## Mise en place (2026-12-08)
- Le jeu démarre sur chaque loader, et LyphBackpack apparaît dans la liste des mods (Mod Menu sur Fabric si installé, bouton « Mods » sur NeoForge).
- Le journal contient la ligne `LyphBackpack loaded`.
- Limite connue : le mod n'ajoute encore rien en jeu.

## Étape 1 : le sac comme objet (2026-12-09)
- Le sac à dos est dans l'onglet créatif « Outils et utilitaires », après les bundles, avec une texture provisoire.
- Recette (provisoire) : ficelle, cuir, ficelle / cuir, coffre, cuir / cuir, cuir, cuir.
- Il ne s'empile pas.
- On ne peut le mettre ni dans un bundle, ni dans une boîte de Shulker.
- Limite connue : il ne s'ouvre pas encore (étapes 2 et 3).
