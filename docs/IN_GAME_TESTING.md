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

## Étape 2 : le sac posé (2026-12-09)
- Accroupi + clic droit sur un bloc, sac en main : le sac est posé, face à soi (modèle provisoire : un pavé brun avec une poche). Clic droit **sans** s'accroupir : rien n'est posé.
- Clic droit sur le sac posé : l'écran du sac (fond de coffre). Ouvert par deux joueurs en même temps : ils voient le même contenu en direct.
- Les boîtes de Shulker et les sacs à dos sont refusés dans l'écran (clic et clic-maj).
- Accroupi, mains vides, clic droit : le sac revient dans l'inventaire avec son contenu.
- Le casser (main, pioche, explosion de TNT, piston) : un seul objet tombe, et il garde son contenu ; en créatif aussi, s'il n'est pas vide.
- Posé dans l'eau : il est immergé, l'eau reste.
- Un entonnoir le remplit et le vide ; un comparateur donne un signal selon son remplissage.
- Jeté dans la lave avec du contenu : le sac disparaît et son contenu tombe dans la lave.

## Étape 3 : le sac porté (2026-12-09)
- Clic droit dans le vide, sac en main : il disparaît de la main (porté, mais **pas encore visible** : étape 4). Avec un sac déjà porté : les deux sont échangés.
- Touche B (Options > Commandes, catégorie « LyphBackpack ») : l'écran du sac porté s'ouvre, avec son contenu. Rien ne se passe si un autre écran est ouvert.
- Accroupi + B : le sac revient dans la main vide (sinon l'inventaire, sinon au sol).
- Reprendre un sac posé (accroupi, mains vides) : il va directement sur le dos si le dos est libre.
- Se déconnecter et revenir : le sac est toujours porté, avec son contenu.
- Mourir sans keepInventory : le sac tombe avec son contenu. Avec `/gamerule keepInventory true` : il est toujours porté à la réapparition.
- En multijoueur, un autre joueur ne peut pas ouvrir le sac porté de quelqu'un.

## Étape 4 : le rendu sur le dos (2026-12-09)
Déjà vu en CI sur Fabric (captures sur la branche `screenshots`) : le sac est collé au dos, poche vers l'extérieur, et suit le corps accroupi. À vérifier en jeu :
- **Sur NeoForge** aussi (la CI n'y prend pas de captures).
- En vue à la troisième personne (F5), de dos et de profil ; en nageant et en volant en élytres.
- Avec un plastron : le sac ne rentre pas dans l'armure.
- Avec une cape : elle disparaît pendant que le sac est porté, et revient quand on le retire.
- Effet d'invisibilité : le sac disparaît aussi.
- En multijoueur : un autre joueur voit le sac sur votre dos.
- Limite connue : le sac n'apparaît pas en vue à la première personne (comme une armure).
