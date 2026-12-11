# Spécification de LyphBackpack

Ce que le mod fait, vu du joueur, et ce qui se passe dans les cas limites. Les choix marqués **(proposé)** attendent la validation de Lyphmeno (questions en bas de page) ; le reste est décidé (DECISIONS.md).

_Dernière mise à jour : 2026-12-11._

## 1. Les objets

| Objet | Forme | Rôle |
|---|---|---|
| Sac à dos | Objet (pile de 1) et bloc | Inventaire transportable, porté sur le dos ou posé |
| Sac de couchage | Objet du mod LyphSleepingBag (optionnel), accroché au sac | Dormir n'importe où, sans point de réapparition |

Visuels provisoires tant que le design n'est pas fait (STYLE.md du handbook ; référence retenue par Lyphmeno : le sac « Camping Backpack », un add-on Bedrock) : un même modèle cubique 16×16 sert pour l'objet, le bloc posé et le sac porté.

## 2. Contenu du sac
- **27 emplacements** (un coffre simple) au départ. La taille vient du **niveau** du sac (composant de données), pour que les améliorations ajoutent des rangées sans changer le format de sauvegarde.
- Le contenu vit **dans l'objet** (composant de données), comme une boîte de Shulker : il suit le sac quand on le jette, le ramasse, le pose ou le porte.
- **Ce qui ne rentre pas dans un sac** : les objets que le jeu refuse déjà dans un conteneur portable (boîtes de Shulker, autres sacs à dos : `Item#canFitInsideContainerItems`), plus le tag de données `lyph_backpack:not_storable` (vide par défaut, pour les modpacks). Donc **pas de sac dans un sac**, ni directement, ni par une boîte de Shulker. Le sac ne rentre pas non plus dans un bundle ni dans une boîte de Shulker.
- Ouvrir le sac affiche l'écran d'un coffre, avec le nom du sac (renommable à l'enclume), plus un panneau d'**emplacements spécialisés** à droite : longue-vue et lanterne (§12 à §14), et le sac de couchage si LyphSleepingBag est installé (§5).

## 3. Porter le sac
- Le sac porté est **en plus** de l'armure : le plastron, les élytres et le sac coexistent.
- **Sans mod d'emplacements** : le sac porté est stocké sur le joueur (attachement de données du loader), sauvegardé avec lui.
- **Avec un mod d'emplacements** : il va dans sa case « dos » (§9).
- **Mettre le sac** : clic droit dans le vide avec le sac en main, comme une armure. Si un sac est déjà porté, les deux sont échangés.
- **Retirer le sac** : touche « ouvrir le sac » en restant accroupi → il va dans la main vide, sinon dans l'inventaire, sinon il est posé au sol devant soi comme objet.
- **Ouvrir le sac porté** : une touche (défaut **B**), seulement si aucun écran n'est ouvert.
- **Ouvrir un sac tenu en main** : non. Un sac s'ouvre porté ou posé, pas depuis l'inventaire : c'est ce qui donne du sens au fait de le porter.
- Visible sur le dos pour tous les joueurs ; décalé vers l'extérieur quand un plastron est porté ; caché si le joueur est invisible. La cape du joueur est cachée quand un sac est porté.
- Les autres joueurs voient le sac mais **pas son contenu** : seul l'aspect (niveau, sac de couchage présent) est synchronisé.

## 4. Poser le sac
- **Poser** : accroupi + clic droit sur un bloc, sac en main. Orienté face au joueur. Hors d'un bloc plein (petite forme), peut être immergé (waterlogged).
- **Ouvrir** : clic droit sur le sac posé. Plusieurs joueurs peuvent l'ouvrir en même temps et voient le même contenu en direct, comme un coffre.
- **Reprendre** : accroupi + clic droit main vide → le sac va directement sur le dos s'il est libre, sinon dans l'inventaire.
- **Casser** (à la main, rapide) : le sac tombe **comme objet avec tout son contenu**, comme une boîte de Shulker. Jamais de contenu éparpillé.
- **Explosion** : même règle (l'objet tombe, intact).
- **Entonnoirs et comparateurs** : le sac posé se comporte comme un coffre (remplissage, vidage, signal).
- Le sac posé n'est pas un point de réapparition et ne fait rien d'autre.

## 5. Sac de couchage (avec LyphSleepingBag seulement)
Le sac de couchage est un mod séparé et optionnel, **LyphSleepingBag** (DECISIONS.md, 2026-12-09) : c'est lui qui définit l'objet (16 couleurs, tag `lyph_sleepingbag:sleeping_bags`) et toutes les règles du sommeil (règle du lit de paille de 26.3 : jamais de point de réapparition, refus sans explosion dans le Nether et l'End). LyphBackpack passe uniquement par son API publique, version 1 (`io.github.lyphmods.sleepingbag.api.SleepingBags`, voir le docs/API.md de LyphSleepingBag).

Si LyphSleepingBag est installé :
- **Case dédiée** dans l'écran du sac : n'accepte qu'un objet pour lequel `SleepingBags.isSleepingBag(stack)` est vrai. On y accroche un sac de couchage, on l'en retire, on en change la couleur. L'objet accroché est gardé dans le composant de données du sac à dos, avec le contenu : il suit le sac partout (porté, posé, jeté, mort).
- **Rendu** : le rouleau se dessine sur le sac (porté, posé, en objet) dans la couleur donnée par `SleepingBags.color(stack)`. Pendant que le porteur dort, `SleepingBags.isInSleepingBag(player)` est vrai (côté client aussi, sans réseau) et le rouleau est caché sur le sac.
- **Dormir** : avec un sac porté qui a un sac de couchage accroché, une touche **(proposé : N)** envoie « dormir » au serveur, qui appelle `SleepingBags.trySleep(player, objet de la case)`. LyphSleepingBag déroule le sac de couchage aux pieds du joueur, dans la direction de son regard, applique toutes les règles et affiche lui-même les messages de refus. LyphBackpack ne gère aucun message ni aucune règle de sommeil.
- **L'objet ne quitte jamais la case** pendant le sommeil (`trySleep` le lit seulement) : au réveil, il n'y a rien à rendre, le sac de couchage est « réenroulé sur le sac » sans rien faire.
- **Sac à dos retiré ou posé pendant le sommeil** (commande, autre mod, mod d'emplacements) **ou sac de couchage retiré de sa case** : LyphBackpack appelle `SleepingBags.rollUp(player)`, qui réveille le joueur et réenroule le sac déroulé. Un joueur qui dort ne peut pas lui-même ouvrir, retirer ou poser son sac ; ce cas vient donc toujours de l'extérieur.
- **Recette « sac avec sac de couchage »** : sac à dos + n'importe quel sac de couchage du tag, résultat avec ce sac de couchage accroché (sa couleur est gardée). Recette conditionnelle, active seulement si LyphSleepingBag est chargé.
- Le mod est déclaré comme dépendance **optionnelle** (`suggests` sur Fabric, `type = "optional"` sur NeoForge).

Sans LyphSleepingBag : ni case, ni rendu, ni touche, ni recette, et aucune classe de l'API n'est chargée. Si on retire LyphSleepingBag d'un monde, les sacs de couchage accrochés sont perdus (comportement normal de Minecraft quand on retire un mod).

## 6. Mort du joueur
- **Sans keepInventory** : le sac porté tombe **comme objet, avec son contenu**, avec le reste de l'inventaire. Il peut donc brûler (§7) ou disparaître au bout de 5 minutes, comme le reste. Une protection (tombe) viendra d'un futur mod Lyph de base, pas de celui-ci.
- **Avec keepInventory** : le joueur réapparaît avec son sac sur le dos.
- Avec un mod d'emplacements, c'est lui qui gère la mort (ses propres règles de conservation).

## 7. Le sac comme objet au sol
- Détruit par la lave, le feu, un cactus ou le vide : **le contenu tombe** (sauf dans le vide), comme une boîte de Shulker détruite.
- Pas résistant au feu.

## 8. Multijoueur et sécurité
- Toutes les règles sont appliquées par le serveur ; le client envoie seulement « ouvrir », « retirer », « dormir ».
- **Pas de duplication** : un écran de sac se ferme dès que le sac n'est plus là où il a été ouvert (sac retiré, cassé, déplacé, joueur mort ou trop loin). Le sac lui-même ne peut pas être déplacé pendant qu'il est ouvert.
- Un seul joueur peut ouvrir le sac qu'il porte : lui-même.
- Un serveur doit avoir le mod ; un client sans le mod ne peut pas rejoindre (contenu enregistré).

## 9. Mods d'emplacements (compat/)
- Si un mod d'emplacements est présent, le sac se porte dans **sa** case « dos », et toutes les règles du §3 s'appliquent (touche, rendu, mort gérée par le mod).
- Un sac déjà porté via l'attachement (mod ajouté en cours de partie) reste porté et utilisable ; le prochain sac mis va dans la case du mod.
- **Les trois mods sont soutenus** (Accessories, Trinkets Updated, Curios), chacun dans son propre package `compat/`, dès qu'il existe pour la version du jeu : en 26.3, Trinkets Updated (Fabric et NeoForge) et Curios (NeoForge) ; Accessories quand il passera en 26.x (COMPATIBILITY.md).
- Si plusieurs sont présents, un seul sert, dans cet ordre : Accessories, puis Curios (NeoForge), puis Trinkets Updated. Accessories et ses couches de compatibilité absorbent déjà les cases de Curios et Trinkets.
- Sans aucun de ces mods, rien ne manque : le sac porté reste compatible avec les élytres et le plastron.
- **Plus tard, tout à la fin** : sans mod d'emplacements, une case « dos » ajoutée à l'écran d'inventaire, pour la clarté.

## 10. Améliorations (plus tard)
- Pas de paliers fer, diamant, netherite : un thème propre (améthyste ?), à décider avec le design.
- Techniquement : chaque niveau ajoute une rangée (27 → 36 → 45 → 54). Un sac amélioré garde son contenu.

## 11. Hors périmètre (pour l'instant)
Filtres, ramassage automatique, outils intégrés, réservoirs de fluides, couleurs du sac lui-même : rien de tout cela sans décision explicite.

Idée de Lyphmeno (2026-12-08), à décider plus tard : **une fusion sac à dos + élytres**.

## 12. Emplacements spécialisés (2026-12-11)
Des cases à part, à droite de la grille, qui n'acceptent chacune qu'une sorte d'objet et donnent un effet au sac. Même modèle pour toutes : longue-vue (§13), lanterne (§14), et plus tard le sac de couchage (§5).
- **Une case par sorte**, un seul objet par case. Ce qu'une case accepte est un **tag d'objets** (`lyph_backpack:spyglasses`, `lyph_backpack:lanterns`), pour que les modpacks y ajoutent les objets des autres mods.
- L'objet rangé **suit le sac partout**, comme son contenu : porté, posé, repris, jeté, mort, onglet créatif (clic molette avec données). Il est gardé dans un composant de données à part, `lyph_backpack:attachments`, pas dans les 27 cases : les améliorations (§10) peuvent ajouter des rangées sans le déplacer.
- Les **entonnoirs** ne voient que la grille, jamais les emplacements spécialisés (un entonnoir ne vole pas la lanterne d'un sac posé).
- Un sac **détruit au sol** (lave, cactus…) laisse tomber aussi ses objets d'emplacements.
- Les **autres joueurs** voient les objets d'emplacements (la lanterne sur le dos) : ils font partie de l'aspect synchronisé, contrairement au contenu de la grille.
- Clic-maj depuis l'inventaire : une longue-vue ou une lanterne va d'abord dans sa case si elle est libre, sinon dans la grille.

## 13. Emplacement longue-vue : le zoom (2026-12-11)
Décision de Lyphmeno (handbook, BRAND.md) : le zoom n'existe que lorsqu'une longue-vue est rangée dans son emplacement du sac **porté**. Ce n'est pas un module de LyphEssentials.
- **Touche maintenue** (défaut **C**, Options › Commandes, catégorie « LyphBackpack ») : le champ de vision se resserre tant qu'elle est enfoncée, et revient en la relâchant.
- **Molette pendant l'appui** : règle le zoom (vers le haut, plus près), entre ×1,5 et ×20 ; la molette ne change alors pas d'objet dans la barre. Chaque nouvel appui repart du zoom de départ.
- **Souris** : la sensibilité baisse avec le zoom (divisée par le facteur de zoom), pour viser aussi finement qu'à vue normale.
- **Options** (menu Lyph de LyphCore, propres à chaque joueur) : zoom de départ (×1,5 à ×10, défaut ×4), transition fluide (oui par défaut ; sinon le zoom est immédiat), sensibilité pendant le zoom (×0,25 à ×2 de la baisse automatique, défaut ×1).
- **Ni écran ni son de lunette** : pas de cache noir comme la longue-vue en main, la vue reste libre ; les sons de la longue-vue jouent au début et à la fin du zoom, **entendus aussi par les joueurs autour**, comme avec la longue-vue en main (le client prévient le serveur, qui les joue aux autres ; le joueur lui-même les entend tout de suite, sans attendre le serveur).
- Conditions, vérifiées à chaque image : sac porté avec une longue-vue dans sa case, joueur vivant, pas en spectateur, aucun écran ouvert. Dès qu'une condition tombe, le zoom s'arrête (en douceur si la transition est fluide).
- **Cas limites** :
  - sac retiré, posé, échangé ou tombé pendant le zoom : le zoom s'arrête ;
  - longue-vue retirée de sa case (il faut ouvrir l'écran, ce qui coupe déjà le zoom) : plus de zoom à la prochaine pression ;
  - mort : le zoom s'arrête ; avec keepInventory, il revient à la prochaine pression ;
  - **longue-vue vanilla tenue en main et utilisée** : elle garde son comportement vanilla (cache, zoom ×10) et notre zoom est suspendu tant qu'elle vise, pour ne jamais cumuler les deux ;
  - vue à la troisième personne : le zoom marche aussi (il resserre la caméra) ;
  - serveur ou client sans le mod : impossible de se connecter (le mod ajoute un objet et un bloc, il doit être des deux côtés). Le zoom lui-même est purement client ; seuls son début et sa fin sont envoyés au serveur, pour les sons (voir « Ni écran ni son de lunette »).

## 14. Emplacement lanterne (2026-12-11)
- Accepte les lanternes : lanterne, lanterne des âmes, les huit lanternes en cuivre, et celles des autres mods par le tag `lyph_backpack:lanterns` (qui inclut `#c:lanterns` s'il existe).
- **Visible** : la lanterne pend sur le côté du sac, porté comme posé, avec son propre modèle (une lanterne d'un autre mod garde son apparence).
- **Lumière** (choix détaillé dans DECISIONS.md, 2026-12-11) :
  - **sac posé** : vraie lumière de bloc, au niveau de la lanterne rangée (15 pour une lanterne, 10 pour une lanterne des âmes), par le moteur de lumière du jeu : rien à faire tenir avec Sodium ;
  - **sac porté** : la lanterne éclaire **si un mod de lumière dynamique est installé** (LambDynamicLights, Fabric et NeoForge) : le joueur émet alors la lumière de sa lanterne, comme s'il la tenait en main. Sans un tel mod, elle est seulement visible, comme une lanterne tenue en main en vanilla.
- Pas d'effet de jeu à la place de la lumière (vision nocturne ou autre) : ce serait une triche par rapport à vanilla.

## Questions ouvertes (Lyphmeno)
Répondues le 2026-12-08 (DECISIONS.md). Restent :
1. Geste pour dormir (§5, proposé : touche N).
2. Licence du mod.
