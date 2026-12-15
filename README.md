# Dual Tanks

Jeu d'artillerie 2D à deux joueurs sur le même clavier (Java + StdDraw).
Détruisez le tank adverse avant qu'il ne détruise le vôtre : chaque joueur a 10 vies.

## Jouer dans le navigateur (sans rien installer)

Une version HTML5 du jeu, avec les mêmes règles et un mode **1 joueur contre l'ordinateur**, est dans `Dual tanks/web/`.
Ouvrez `Dual tanks/web/index.html` dans un navigateur (double-clic), puis cliquez sur la fenêtre pour lui donner le focus clavier.
Elle charge les images depuis `Dual tanks/src/`.

## Lancer la version Java

Prérequis : un JDK 8 ou plus récent.

```bash
cd "Dual tanks"
./run.sh        # Linux / macOS   (run.bat sous Windows)
```

Sous Eclipse, importer le dossier `Dual tanks` comme projet existant et lancer `Main`.
La fenêtre doit avoir le focus clavier : cliquez dessus une fois.

## Commandes

| Action                    | Joueur 1 (bleu)               | Joueur 2 (rouge, clavier AZERTY) |
|---------------------------|-------------------------------|----------------------------------|
| Se déplacer               | ← →                           | S / F                            |
| Relever / abaisser canon  | ↑ ↓                           | E / D                            |
| Obus de base (maintenir)  | Espace                        | Q                                |
| Obus barrage (3 obus)     | 1 (pavé num. ou rangée du haut) | W                              |
| Missile vertical          | 2                             | Z                                |
| Mine                      | 3                             | A                                |
| Quitter la partie         | Échap                         | Échap                            |

## Règles

- **Obus** : 2 dégâts, rechargement 0,6 s, trajectoire balistique selon l'angle du canon (le réticule montre la visée).
- **Barrage** : salve de 3 obus en éventail, 1 dégât chacun, 2 par partie.
- **Missile vertical** : monte, se place au-dessus de l'adversaire puis plonge (3 dégâts, 1 par partie). Un trait orange annonce l'impact : on peut l'esquiver.
- **Mine** : posée au sol (visible des deux joueurs), 2 dégâts quand l'adversaire passe dessus (2 par partie). Elle ne blesse pas son propriétaire.
- Chaque explosion **creuse un cratère** dans le terrain ; les tanks tombent dans les trous et ne franchissent pas les marches trop hautes. Les parois de cratère trop raides **s'éboulent** (pente limitée à 180 entre deux colonnes) : un tank n'est jamais piégé au fond d'un trou.
- **Mort subite** : après 60 s, chaque tank perd 1 PV toutes les 4 s (à PV égaux : match nul), donc plus de partie sans fin. Version navigateur : choix du niveau de l'ordinateur (Facile / Normal / Difficile, ou touches 1-2-3).
- Le terrain est généré au hasard à chaque partie, avec deux plateformes de départ à la même hauteur.

## Simulation d'équilibrage

`node tools/sim_run.js 300` rejoue 300 parties IA contre IA (le vrai script de `web/index.html`, sans navigateur) et affiche taux de victoire J1/J2, durée, efficacité des armes et tanks bloqués.
