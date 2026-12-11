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

## 2026-12-11 — Emplacements spécialisés : longue-vue et lanterne (SPEC.md §12 à §14)
Demande de Lyphmeno, choix laissés à l'agent :
- **Stockage** : composant de données à part, `lyph_backpack:attachments` (même type que le contenu vanilla, `ItemContainerContents`, une position par sorte d'emplacement), et non des cases de plus dans `minecraft:container`. Pourquoi : les améliorations ajouteront des rangées à la grille sans déplacer ces objets ; les entonnoirs et comparateurs ne les voient pas ; l'infobulle du contenu ne les mélange pas à la grille. Le sac posé les garde dans son entité de bloc et les recopie dans l'objet (composants implicites, table de butin).
- **Écran** : un panneau à droite du fond de coffre, une case par sorte avec une icône fantôme. Le sac de couchage (étape 5) y prendra sa place.
- **Touche du zoom : C, dans la catégorie « LyphBackpack »** (règle du handbook : une catégorie au nom du mod ; « catégorie de touches Lyph » lu comme la catégorie du mod Lyph). C est aussi la touche vanilla « Enregistrer la barre d'outils » (créatif) : gardée parce que Lyphmeno l'a demandée (habitude d'OptiFine) et que le conflit ne joue qu'en créatif, en maintenant C puis un chiffre ; signalé à Lyphmeno.
- **Zoom** : de ×1,5 à ×20, repart du zoom de départ à chaque appui (prévisible) ; molette ×1,15 par cran ; transition fluide par approche exponentielle (environ 0,1 s) ; sensibilité divisée par le zoom puis multipliée par l'option. Le calcul vit dans `core` (Java pur, testé).
- **Branchement** (vérifié dans le code de 26.3) : champ de vision par un **mixin sur les deux loaders** (`CameraMixin`), car l'événement de NeoForge `ViewportEvent.ComputeFov` est aussi déclenché pour le champ de vision de la main : l'utiliser aurait grossi la main pendant le zoom, ce que la longue-vue vanilla ne fait pas. Souris et molette : événements sur NeoForge (`CalculatePlayerTurnEvent`, `InputEvent.MouseScrollingEvent`), mixins sur Fabric qui n'a pas d'API (`MouseHandlerMixin`, MixinExtras). Sur NeoForge, la baisse de sensibilité passe par l'inverse de la formule vanilla (racine cubique, `ZoomMath#vanillaSensitivityFor`) ; sur Fabric, le mouvement final est multiplié.
- **Longue-vue vanilla utilisée** : notre zoom est suspendu, jamais cumulé.
- **Lumière de la lanterne**, trois options étudiées :
  1. *Visuel seulement* : sûr et gratuit, mais une lanterne qui n'éclaire pas déçoit, surtout posée.
  2. *Vraie lumière faite par nous* : des blocs de lumière invisibles qui suivent le joueur. Écartée : des changements de blocs côté serveur à chaque pas, des reconstructions de chunks (saccades, encore plus avec Sodium), des conflits avec l'eau, les plantes et les blocs des autres mods, et des blocs oubliés en cas de crash.
  3. *Effet réduit* (vision nocturne, aura) : écartée, c'est un gain de jeu que la lanterne n'a pas en vanilla.
  **Choix** : sac **posé**, vraie lumière de bloc (propriété d'état `lantern_light`, moteur de lumière du jeu, gratuit et compatible Sodium) ; sac **porté**, visuel, plus vraie lumière **déléguée aux mods de lumière dynamique** quand ils sont là : compat LambDynamicLights (Fabric et NeoForge, client), qui calcule déjà cette lumière pour les objets tenus en main et est fait pour tenir avec Sodium. Sans eux, comportement vanilla : un objet porté n'éclaire pas.
- **LyphCore embarqué** (0.1.0, handbook, ENGINEERING.md) pour les options du zoom, toutes en `Scope.CLIENT`.

- **Sons du zoom (ajout du 2026-12-11, demande de Lyphmeno)** : ceux de la longue-vue vanilla (`SPYGLASS_USE`, `SPYGLASS_STOP_USING`), entendus par tous comme en vanilla. Le client les joue tout de suite pour lui-même et envoie `ZoomPayload` ; le serveur (`ZoomSounds`) les joue aux autres joueurs, en excluant le joueur qui zoome. Il n'accepte un début qu'avec une longue-vue dans le sac porté, et un seul début avant chaque fin, pour qu'un client ne fasse pas entendre plus que la longue-vue vanilla.

## Ouvert
- Licence du mod (provisoirement « All Rights Reserved »).
- Geste pour dormir depuis le sac (SPEC.md §5, proposé : touche N).
