# LyphBackpack — instructions for Claude

Fabric + NeoForge mod of the Lyph brand: a backpack in the vanilla spirit, worn on the back (never in place of the chestplate), placeable on the ground, with a sleeping bag to skip the night anywhere without changing the respawn point. The full specification is in [docs/SPEC.md](docs/SPEC.md).

## Rules shared by all Lyph mods
They live in the **[Lyphmods/handbook](https://github.com/Lyphmods/handbook)** repository and apply here without exception:
- `ENGINEERING.md`: multiloader architecture, `core/` in pure Java, compatibility with other mods, updates, quality, docs, languages (docs in English, conversations with Lyphmeno in French).
- `GIT.md`: **commits and pushes in Lyphmeno's name only**, without attribution lines; messages in **Conventional Commits**; `main` always testable; `ci-check` branch.
- `BRAND.md` (naming) and `STYLE.md` (art direction and sounds, before touching visuals or sounds).

In a cloud session, also attach `Lyphmods/handbook` read-only and read it before starting.

## Before starting a task
1. Read `docs/TODO.md` (short view) then `docs/ROADMAP.md`: the current step.
2. Read `docs/SPEC.md` for the expected behaviour, `docs/ARCHITECTURE.md` if the task touches several modules.
3. Read `docs/DECISIONS.md` before questioning a choice.

## Modules
- `common/`: everything that doesn't depend on a loader. Package `core` = pure Java (checked by `CoreIsolationTest`).
- `fabric/`, `neoforge/`: thin. Only the loader's entry points, events, networking and registration, behind the interfaces of `common/.../platform`.
- `compat/` (in each module concerned): slot mods and other integrations, loaded only if they are present.

## Commands
- `./gradlew :common:test`: unit tests (fast, without Minecraft). **Run before declaring a task done.**
- `./gradlew build`: compiles the three modules, JUnit tests, **server GameTests** (`fabric/src/gametest`, on Fabric: `./gradlew :fabric:runGameTest`) and jars (`fabric/build/libs`, `neoforge/build/libs`).
- `./gradlew :fabric:runClient` / `:neoforge:runClient` (and `runServer`): launch the game on one loader.
- Minecraft sources: those of the `common` module (NeoForm, official names), visible in the IDE. Check a class or method rather than guessing.

## Working without Gradle (cloud session without network)
- CI (`.github/workflows/build.yml`) builds Fabric and NeoForge in two separate jobs, on any branch. Push to `ci-check` (`git push --force origin HEAD:ci-check`), then read the result with `gh api repos/Lyphmods/LyphBackpack/actions/runs?branch=ci-check` and the job logs (`gh api .../actions/jobs/<id>/logs`).
- CI also starts a real server on each loader (`.github/smoke-server.sh`): it fails if the server doesn't reach "Done" or if its log reports a mod error (registration, block state, JSON recipe or tag).
- Rendering: `screenshots.yml` (started by hand: `gh api -X POST repos/Lyphmods/LyphBackpack/actions/workflows/screenshots.yml/dispatches -f ref=ci-check`) runs the Fabric client test and publishes its screenshots on the `screenshots` branch; read them with `git fetch origin +screenshots:refs/remotes/origin/screenshots` then `git show origin/screenshots:<name>.png > <name>.png`. To do after any rendering change.
- Minecraft signatures and code: `inspect.yml` (started by hand with `inputs[classes]`, `inputs[mode]=javap|source|list`, `inputs[project]=common|fabric|neoforge`), then read the job log.
- API reference: the sources of Fabric API (`git clone --depth 1 -b 26.3 https://github.com/FabricMC/fabric`) and NeoForge (`git clone --depth 1 -b 26.3.x https://github.com/neoforged/NeoForge`).

## End of task
1. `./gradlew :common:test` passes (or CI is green, in a cloud session).
2. `docs/ROADMAP.md` and `docs/TODO.md` up to date.
3. Every decision → `docs/DECISIONS.md`; every contact point with Minecraft → `docs/PORTING.md`; every mixin → `docs/COMPATIBILITY.md`.
4. What must be checked in game: tell Lyphmeno, with what to look at, **on both loaders**, and write it in `docs/IN_GAME_TESTING.md`.
