# Spécification de LyphBackpack

Ce que le mod fait, vu du joueur, et ce qui se passe dans les cas limites. Les choix marqués **(proposé)** attendent la validation de Lyphmeno (questions en bas de page) ; le reste est décidé (DECISIONS.md).

_Dernière mise à jour : 2026-12-08._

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
- Ouvrir le sac affiche l'écran d'un coffre, avec le nom du sac (renommable à l'enclume), plus une case pour le sac de couchage si LyphSleepingBag est installé (§5).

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
Le sac de couchage est un mod séparé et optionnel, **LyphSleepingBag** (DECISIONS.md, 2026-12-09) : c'est lui qui définit l'objet, ses 16 couleurs et toutes les règles du sommeil. Si LyphSleepingBag est installé :
- l'écran du sac a une **case dédiée** qui n'accepte qu'un sac de couchage : on en accroche un, on le retire ou on en change la couleur ;
- le sac de couchage accroché se voit sur le sac (porté, posé, en objet), dans sa couleur ;
- le sac à dos a une seconde recette, **avec** sac de couchage (recette conditionnelle) ;
- avec un sac porté qui a un sac de couchage, une touche **(proposé : N)** déroule le sac de couchage et couche le joueur, selon les règles de LyphSleepingBag ; au réveil, il se réenroule sur le sac.

Sans LyphSleepingBag : ni case, ni visuel, ni touche, ni recette. Si on retire LyphSleepingBag d'un monde, les sacs de couchage accrochés sont perdus.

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

## Questions ouvertes (Lyphmeno)
Répondues le 2026-12-08 (DECISIONS.md). Restent :
1. Geste pour dormir (§5, proposé : touche N).
2. Licence du mod.
