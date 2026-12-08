# Tests en jeu

Ce que Lyphmeno doit vérifier lui-même, une section par fonctionnalité, **sur les deux loaders** : `./gradlew :fabric:runClient` et `./gradlew :neoforge:runClient`.

## Mise en place (2026-12-08)
- Le jeu démarre sur chaque loader, et LyphBackpack apparaît dans la liste des mods (Mod Menu sur Fabric si installé, bouton « Mods » sur NeoForge).
- Le journal contient la ligne `LyphBackpack loaded`.
- Limite connue : le mod n'ajoute encore rien en jeu.
