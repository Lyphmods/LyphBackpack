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

## 2026-12-08 — Réponses de Lyphmeno aux questions de la spécification
- **Gestes** : clic droit dans le vide sac en main pour le mettre ; accroupi + touche B pour le retirer ; pas d'ouverture depuis la main ou l'inventaire (le sac s'ouvre porté ou posé).
- **Mort** : le sac porté tombe comme un objet, avec son contenu. La protection de l'inventaire à la mort viendra d'un futur mod Lyph « de base » (tombe), pas de celui-ci.
- **Sac de couchage** : objet séparé, en 16 couleurs, réenroulé au réveil. Deux recettes du sac à dos (avec et sans). Une case dédiée dans l'écran du sac permet d'en accrocher un plus tard ou d'en changer la couleur.
- **Mods d'emplacements** : soutenir les trois (Accessories, Trinkets Updated, Curios) chacun dans son `compat/`, tant que ça reste simple ; sinon on s'en passe, le sac porté sans emplacement restant compatible avec les élytres. En 26.3 : Trinkets Updated et Curios ; Accessories à son passage en 26.x.
- Idée notée pour plus tard : fusion sac à dos + élytres.

## 2026-12-09 — Le sac de couchage devient un mod séparé : LyphSleepingBag
Le sac de couchage (objet, couleurs, sommeil sans point de réapparition, réenroulement) vit dans son propre mod, autonome, `Lyphmods/LyphSleepingBag`. LyphBackpack en dépend **de façon optionnelle** : s'il est installé, un package `compat/` ajoute la case dédiée dans l'écran du sac, le rendu sur le sac, la touche pour dormir (qui délègue à LyphSleepingBag) et la recette « sac avec sac de couchage » (recette conditionnelle) ; sinon rien de tout cela n'existe.
Pourquoi : chaque mod a du sens seul (mods Lyph « de base »), LyphBackpack sort plus vite, et la partie la plus risquée se teste à part. LyphSleepingBag est codé en premier ; la compat vient après, contre son API réelle.
Conséquence acceptée : retirer LyphSleepingBag d'un monde fait perdre les sacs de couchage accrochés aux sacs (comportement normal de Minecraft quand on retire un mod).

## 2026-12-09 — Intégration de LyphSleepingBag par son API version 1
LyphSleepingBag est prêt (étapes 1 à 3, CI verte sur les deux loaders). LyphBackpack l'utilise **uniquement** par son API publique, `io.github.lyphmods.sleepingbag.api.SleepingBags` (`isSleepingBag`, `color`, `trySleep`, `isInSleepingBag`, `rollUp`, `SleepResult`), selon son docs/API.md :
- compilation contre le jar `api` de LyphSleepingBag en `compileOnly`, jamais inclus dans notre jar ;
- **une seule classe de compat** importe l'API (`compat/sleepingbag/SleepingBagCompat`), chargée seulement après `isModLoaded("lyph_sleepingbag")` (Fabric) / `ModList.get().isLoaded("lyph_sleepingbag")` (NeoForge), l'identifiant écrit en texte ;
- dépendance déclarée optionnelle : `suggests` (Fabric), `type = "optional"` (NeoForge).
L'objet sac de couchage reste dans la case du sac à dos pendant le sommeil (choix de LyphSleepingBag, « L'objet ne quitte jamais l'inventaire ») : aucune logique de retour au réveil chez nous. Nous appelons `rollUp` si, pendant que le porteur dort, le sac à dos quitte le dos ou est posé, ou si le sac de couchage quitte sa case. Le rouleau est caché sur le sac quand `isInSleepingBag` est vrai.
Pas de code d'intégration avant l'étape 5.

## 2026-12-09 — Démarrage d'un serveur dans la CI
Repris du template du handbook (venu de LyphSleepingBag) : chaque job de la CI démarre un serveur dédié de son loader (`.github/smoke-server.sh`) et échoue s'il n'atteint pas « Done » ou si son journal signale une erreur qui nous concerne. Pourquoi : la compilation ne voit pas les erreurs d'enregistrement, d'états de blocs, ni de recettes et tags JSON, et une session cloud ne peut pas lancer le jeu.

## 2026-12-09 — Étape 1 : composant vanilla, écran à nous, pas encore de niveau
- Le contenu est le composant **vanilla** `minecraft:container` (celui des boîtes de Shulker) : l'entité de bloc du sac posé le lit et l'écrit d'elle-même, la destruction de l'objet au sol le vide, l'info-bulle l'affiche. Aucun composant à nous pour le contenu.
- Menu et écran à nous (`BackpackMenu`, `BackpackScreen`) plutôt que ceux du coffre : les cases doivent refuser ce qui ne rentre pas côté client aussi, et la case du sac de couchage (étape 5) demandera une autre disposition. Le constructeur de `MenuType` étant privé en vanilla (ouvert par chaque loader), le type de menu est construit dans le module du loader.
- Le **niveau** (améliorations) n'est pas ajouté avant l'étape 7 : sans niveau, un sac a 27 cases ; un composant de niveau ajouté plus tard aura 0 par défaut, sans migration.
- Pas de GameTests pour l'instant : la logique de cette étape tient dans des règles vanilla, et le démarrage du serveur en CI vérifie enregistrements, recette et tag. À reprendre quand une règle à nous mérite un test en jeu (étape 2 ou 3).
- Pas de package `core` encore : aucune logique pure à cette étape ; on n'y met pas de code artificiel.

## 2026-12-09 — Étape 2 : le sac posé
- L'entité de bloc hérite de `BaseContainerBlockEntity` : le composant `minecraft:container` passe tout seul de l'objet au bloc et retour. Sa suppression ne répand jamais le contenu (`preRemoveSideEffects` vide) : il part toujours dans l'objet, par la table de butin (`copy_components`, comme la boîte de Shulker) ou par la reprise en main.
- Clic droit simple avec le sac en main : rien n'est posé (le geste servira à le mettre sur le dos) ; seul le clic droit accroupi pose.
- Pistons : le sac posé saute et tombe comme objet (`PushReaction.POPPED`), avec son contenu.
- **GameTests sur Fabric seulement** (`fabric/src/gametest`, lancés par `./gradlew build`, donc par la CI) : la logique testée est dans `common`, identique sur les deux loaders ; côté NeoForge, le démarrage du serveur en CI vérifie le chargement. Écarté pour l'instant : une seconde infrastructure de tests sur NeoForge.

## 2026-12-09 — Étape 3 : le sac porté
- Deux attachements par joueur : le sac complet (sauvegardé, jamais synchronisé) et son **aspect** sans contenu (sauvegardé, synchronisé à tous les clients qui voient le joueur) : les autres voient le sac, pas ce qu'il contient (SPEC.md §3). Les deux sont copiés à la mort, ce qui ne compte qu'avec keepInventory.
- Le client n'envoie qu'un message sans contenu, « touche du sac pressée » ; le serveur décide d'ouvrir ou de retirer selon que le joueur est accroupi.
- L'écran du sac porté écrit chaque changement dans le sac porté lui-même et n'est valide que tant que **ce même objet** est porté par un joueur vivant : retirer, échanger ou mourir ferme l'écran.
- Mort : sur NeoForge, le sac est ajouté à la liste des butins de mort (`LivingDropsEvent`), que les mods de tombe récupèrent ; Fabric n'a pas d'équivalent, il est ajouté au monde après la mort.

## 2026-12-09 — Étape 4 : le rendu sur le dos, sans mixin
- La couche dessine le **modèle de bloc du sac posé** : un seul modèle à faire évoluer avec le design.
- La couche retrouve le joueur par l'identifiant d'entité de son état de rendu (`AvatarRenderState#id`) et lit l'aspect synchronisé : pas de donnée ajoutée à l'état de rendu, donc ni mixin sur Fabric (qui n'a pas d'événement d'extraction) ni double code.
- Cape : `LivingEntityFeatureRenderEvents.ALLOW_CAPE_RENDER` (Fabric) et un modificateur d'état de rendu (NeoForge).
- **Captures d'écran en CI** : `screenshots.yml` (lancé à la main) fait tourner le test client Fabric sous un écran virtuel (Xvfb, OpenGL logiciel de Mesa par EGL : SDL3 ne trouve pas de visuel GLX sur Xvfb) et publie les images sur la branche `screenshots`, réécrite à chaque fois. Exception assumée à la règle « une seule branche `ci-check` » : c'est une branche de résultats, poussée par la CI. Pourquoi : une session cloud ne peut ni lancer le jeu ni télécharger les artefacts de la CI, mais peut lire une branche.

## Ouvert
- Licence du mod (provisoirement « All Rights Reserved »).
- Geste pour dormir depuis le sac (SPEC.md §5, proposé : touche N).
- Comment le jar `api` de LyphSleepingBag arrive dans LyphBackpack (ROADMAP.md, étape 5).
