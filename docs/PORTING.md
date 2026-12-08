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
| `net.neoforged.fml.common.Mod` | neoforge | `LyphBackpackNeoForge` | Point d'entrée NeoForge |
