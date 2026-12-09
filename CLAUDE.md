# LyphBackpack — instructions pour Claude

Mod Fabric + NeoForge de la marque Lyph : un sac à dos dans l'esprit vanilla, porté sur le dos (jamais à la place du plastron), posable au sol, avec un sac de couchage pour passer la nuit n'importe où sans changer son point de réapparition. La spécification complète est dans [docs/SPEC.md](docs/SPEC.md).

## Règles communes à tous les mods Lyph
Elles vivent dans le dépôt **[Lyphmods/handbook](https://github.com/Lyphmods/handbook)** et s'appliquent ici sans exception :
- `ENGINEERING.md` : architecture multiloader, `core/` en Java pur, compatibilité avec les autres mods, mises à jour, qualité, doc.
- `GIT.md` : **commits et push au nom de Lyphmeno uniquement**, sans ligne d'attribution ; messages en **Conventional Commits** ; `main` toujours testable ; branche `ci-check`.
- `BRAND.md` (nommage) et `STYLE.md` (direction artistique, avant de toucher aux visuels).

Dans une session cloud, rattacher aussi `Lyphmods/handbook` en lecture et le lire avant de commencer.

## Avant de commencer une tâche
1. Lire `docs/TODO.md` (vue courte) puis `docs/ROADMAP.md` : l'étape en cours.
2. Lire `docs/SPEC.md` pour le comportement attendu, `docs/ARCHITECTURE.md` si la tâche touche à plusieurs modules.
3. Lire `docs/DECISIONS.md` avant de remettre en cause un choix.

## Modules
- `common/` : tout ce qui ne dépend pas d'un loader. Package `core` = Java pur (vérifié par `CoreIsolationTest`).
- `fabric/`, `neoforge/` : minces. Seulement les entrées du loader, ses événements, son réseau et ses enregistrements, derrière les interfaces de `common/.../platform`.
- `compat/` (dans chaque module concerné) : mods d'emplacements, chargés seulement s'ils sont présents.

## Commandes
- `./gradlew :common:test` : tests unitaires (rapides, sans Minecraft). **À lancer avant de déclarer une tâche finie.**
- `./gradlew build` : compilation des trois modules, tests JUnit, **GameTests serveur** (`fabric/src/gametest`, sur Fabric : `./gradlew :fabric:runGameTest`) et jars (`fabric/build/libs`, `neoforge/build/libs`).
- `./gradlew :fabric:runClient` / `:neoforge:runClient` (et `runServer`) : lancer le jeu sur un loader.
- Sources de Minecraft : celles du module `common` (NeoForm, noms officiels), visibles dans l'IDE. Vérifier une classe ou une méthode plutôt que deviner.

## Travailler sans pouvoir lancer Gradle (session cloud sans réseau)
- La CI (`.github/workflows/build.yml`) construit Fabric et NeoForge dans deux jobs séparés, sur toute branche. Pousser sur `ci-check` (`git push --force origin HEAD:ci-check`), puis lire le résultat avec `gh api repos/Lyphmods/LyphBackpack/actions/runs?branch=ci-check` et les logs des jobs (`gh api .../actions/jobs/<id>/logs`).
- La CI démarre aussi un vrai serveur sur chaque loader (`.github/smoke-server.sh`) : elle échoue s'il n'atteint pas « Done » ou si son journal signale une erreur du mod (enregistrement, état de bloc, recette ou tag JSON).
- Rendu : `screenshots.yml` (lancé à la main : `gh api -X POST repos/Lyphmods/LyphBackpack/actions/workflows/screenshots.yml/dispatches -f ref=ci-check`) fait tourner le test client Fabric et publie ses captures sur la branche `screenshots` ; les lire avec `git fetch origin screenshots:refs/remotes/origin/screenshots` puis `git show origin/screenshots:<nom>.png > <nom>.png`. À faire après tout changement de rendu.
- Signatures et code de Minecraft : `inspect.yml` (lancé à la main avec `inputs[classes]`, `inputs[mode]=javap|source`, `inputs[project]=common|fabric|neoforge`), puis lire le log du job.
- Référence d'API : les sources de Fabric API (`git clone --depth 1 -b 26.3 https://github.com/FabricMC/fabric`) et de NeoForge (`git clone --depth 1 -b 26.3.x https://github.com/neoforged/NeoForge`).

## Fin de tâche
1. `./gradlew :common:test` passe (ou la CI est verte, en session cloud).
2. `docs/ROADMAP.md` et `docs/TODO.md` à jour.
3. Toute décision → `docs/DECISIONS.md` ; tout point de contact avec Minecraft → `docs/PORTING.md` ; tout mixin → `docs/COMPATIBILITY.md`.
4. Ce qui doit être vérifié en jeu : le dire à Lyphmeno, avec quoi regarder, **sur les deux loaders**, et l'écrire dans `docs/IN_GAME_TESTING.md`.
