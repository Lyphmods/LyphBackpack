# Spécification de LyphBackpack

Ce que le mod fait, vu du joueur, et ce qui se passe dans les cas limites. Les choix marqués **(proposé)** attendent la validation de Lyphmeno (questions en bas de page) ; le reste est décidé (DECISIONS.md).

_Dernière mise à jour : 2026-12-08._

## 1. Les objets

| Objet | Forme | Rôle |
|---|---|---|
| Sac à dos | Objet (pile de 1) et bloc | Inventaire transportable, porté sur le dos ou posé |
| Sac de couchage | Objet séparé (16 couleurs), accroché au sac | Dormir n'importe où, sans point de réapparition |

Visuels provisoires tant que le design n'est pas fait (STYLE.md du handbook) : un même modèle cubique 16×16 sert pour l'objet, le bloc posé et le sac porté.

## 2. Contenu du sac
- **27 emplacements** (un coffre simple) au départ. La taille vient du **niveau** du sac (composant de données), pour que les améliorations ajoutent des rangées sans changer le format de sauvegarde.
- Le contenu vit **dans l'objet** (composant de données), comme une boîte de Shulker : il suit le sac quand on le jette, le ramasse, le pose ou le porte.
- **Ce qui ne rentre pas dans un sac** : les objets que le jeu refuse déjà dans un conteneur portable (boîtes de Shulker, autres sacs à dos : `Item#canFitInsideContainerItems`), plus le tag de données `lyph_backpack:not_storable` (vide par défaut, pour les modpacks). Donc **pas de sac dans un sac**, ni directement, ni par une boîte de Shulker. Le sac ne rentre pas non plus dans un bundle ni dans une boîte de Shulker.
- Ouvrir le sac affiche l'écran d'un coffre, avec le nom du sac (renommable à l'enclume), plus **une case à part pour le sac de couchage** (§5), qui n'accepte que lui.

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

## 5. Sac de couchage
- **Objet séparé**, fabriqué à part, en **16 couleurs** (comme les lits). Le sac à dos a **deux recettes** : sans sac de couchage, et avec (sac de couchage blanc par défaut).
- Il s'accroche dans **la case dédiée** de l'écran du sac (§2) : on peut en ajouter un plus tard à un sac fabriqué sans, ou le changer pour une autre couleur. On le retire de la même façon.
- Sa couleur se voit sur le sac (porté, posé, en objet).
- **Dormir** **(proposé)** : avec un sac porté qui a un sac de couchage accroché, une touche (défaut **N**) le déroule au sol devant soi et couche le joueur dedans, en une seule action.
- Il faut **deux blocs libres** au sol (comme un lit), sur un sol solide, sinon message « pas assez de place ».
- **Mêmes règles qu'un lit** : seulement la nuit ou par orage, pas de monstre proche, compte pour le pourcentage de joueurs endormis en multijoueur, fait passer la nuit, remet à zéro le compteur des phantoms.
- **Jamais de point de réapparition** : ni nouveau point, ni message « point de réapparition défini », et le point existant n'est pas touché.
- **Nether, End** et dimensions où les lits explosent : le sac de couchage refuse simplement (« vous ne pouvez pas dormir ici »), **sans explosion**.
- **Au réveil** (matin, bouton « quitter le lit », dégâts, déconnexion) : le sac de couchage se réenroule tout seul sur le sac. Le bloc déroulé n'existe que pendant le sommeil : pas de déco, pas de bloc oublié.
- Un sac de couchage déroulé sans dormeur (après un crash du serveur) disparaît au chargement de son chunk.
- Personne d'autre ne peut se coucher dans le sac de couchage d'un joueur.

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
