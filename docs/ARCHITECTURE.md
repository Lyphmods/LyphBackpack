# Architecture

Organisation multiloader (handbook, ENGINEERING.md ; DECISIONS.md, « Organisation des modules »).

```
build-logic/   plugins Gradle partagés : lyph-common (Java, jar, métadonnées), lyph-loader (compile common dans le jar du loader)
common/        Minecraft vanilla (NeoForm), aucun import de loader
  core/        Java pur, testé par JUnit (CoreIsolationTest vérifie l'absence d'import Minecraft ou loader)
  platform/    interfaces que chaque loader implémente (attachement, réseau, touches, enregistrements) — à venir, étape 3
  client/      code client uniquement (rendu, écrans, touches)
  compat/      mods d'emplacements, chargés seulement s'ils sont présents — à venir, étape 6
fabric/        point d'entrée Fabric, implémentations Fabric de platform/
neoforge/      point d'entrée NeoForge, implémentations NeoForge de platform/
```

## Classes
| Classe | Module | Responsabilité |
|---|---|---|
| `LyphBackpack` | common | Identifiant du mod, journal, `init()` appelé par chaque loader |
| `LyphBackpackFabric` | fabric | Point d'entrée Fabric (`ModInitializer`) |
| `LyphBackpackNeoForge` | neoforge | Point d'entrée NeoForge (`@Mod`) |
| `CoreIsolationTest` | common (test) | Garde-fou : `core` reste en Java pur |

## Prévu (d'après SPEC.md)
- `core` : règles d'admission d'un objet dans un sac, niveaux et taille d'inventaire, place nécessaire au sac de couchage, choix de la destination d'un sac retiré (main, inventaire, sol).
- Données : composant de contenu (liste d'objets + niveau), synchronisé seulement en aspect vers les autres joueurs.
- Le sac porté est lu par une seule interface (`WornBackpack`) : case d'un mod d'emplacements si présent, sinon attachement du joueur.
