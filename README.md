# Citizen Chasse (citizenchasse)

Mod NeoForge **21.1.215** pour Minecraft **1.21.1** (Java 21).
À installer **sur le serveur ET chez tous les joueurs** (le rendu et la touche Alt sont côté client).

## Fonctionnement en jeu

1. **Poids** : chaque animal reçoit un poids à son apparition. Il s'affiche en doré au-dessus de lui (à moins de 12 blocs).
2. **Mort** : quand un animal meurt, la viande ne tombe plus. La bête reste **couchée au sol** (son vrai modèle : la couleur du mouton, la robe du cheval, etc. sont conservées).
   Le cuir, la laine, les plumes, la selle, etc. tombent normalement.
3. **Transport** : visez la carcasse et appuyez sur **Alt gauche** : elle passe dans l'inventaire (1 par case).
   Survolez-la dans l'inventaire pour voir l'espèce, le poids, l'état et le rendement en viande.
   Clic droit sur le sol avec la carcasse pour la reposer.
4. **Table de boucher** : clic droit avec la carcasse pour la poser dessus.
   - Couteau, 1er coup : **vider** la bête (donne des abats).
   - Couteau, coups suivants : **découper** (1 coup par tranche de 25 kg). Au dernier coup, toute la viande tombe.
   - Accroupi + main vide : reprendre la carcasse.
   - Chaque coup use le couteau de 1 (250 utilisations, réparable avec un lingot de fer à l'enclume).
5. Une carcasse laissée au sol pourrit et disparaît au bout de 30 minutes.

La touche se change dans **Options > Commandes > Citizen Chasse**.

## Pêche

- **Filet de pêche** : à poser **dans l'eau** (il faut au moins 12 blocs d'eau autour) et à garnir d'**appâts**
  (appât à poisson, chair putréfiée ou œil d'araignée). Il attrape seul un poisson toutes les 1 à 3 minutes
  et consomme 1 appât par prise. Clic droit pour ouvrir ses 9 cases de prises. Il s'use à chaque prise (64 prises),
  puis se déchire et disparaît ; ses prises tombent alors dans l'eau. Cassé à la main, il se récupère avec son usure
  (barre de durabilité sur l'objet).
- **Support de canne (2 places)** et **Support de canne (4 places)** : à poser au bord de l'eau, **en regardant l'eau**
  (il faut de l'eau à environ 3 blocs devant). Clic droit : on place des cannes à pêche dans les cases bleues.
  Chaque canne pêche seule (une prise toutes les 40 s à 2 min) et perd 1 point de durabilité par prise.
  Les prises (poissons, mais aussi déchets comme en pêche normale ; jamais de trésors) vont dans 9 cases.
  Les cannes sont visibles sur le support. Le menu indique : En pêche / Pas assez d'eau / Plein / Aucune canne.
- **Table de poissonnier** + **Couteau à fileter** (outil différent du couteau de boucher) :
  clic droit avec des poissons pour les poser (toute la pile), puis un coup de couteau = un poisson taillé.
  Cabillaud = 2 filets, saumon = 3 filets, poisson tropical et poissons d'autres mods = 1 filet.
  Le poisson-globe ne se taille pas. Accroupi + main vide : reprendre les poissons.
- Le **poisson entier ne se mange plus** et ne se cuit plus (cabillaud, saumon, poisson tropical) :
  il faut le tailler en filets, qui se cuisent au four, au fumoir ou au feu de camp.
- Le couteau de boucher ne marche pas sur la table de poissonnier et inversement.

## Piège à lapin

- À poser sur de l'herbe, de la terre, du sable, de la neige ou du gravier, **à l'air libre**.
- Mettre un **appât** dans le piège : carotte, carotte dorée ou pissenlit.
- Toutes les 2 à 5 minutes, un lapin se fait prendre (1 appât consommé), à condition qu'**aucun joueur ne soit
  à moins de 6 blocs** (sinon : « Trop de bruit »).
- La prise est une **carcasse de lapin** avec son poids (à vider et découper sur la table de boucher),
  + 1 peau de lapin, et 1 chance sur 10 d'avoir une patte de lapin.
- La porte du piège se referme quand un lapin est pris ; il faut le vider pour qu'il se réarme.
- Le piège s'use (32 prises) ; cassé à la main, il se récupère avec son usure.

## Appâts

- **Appât à poisson** : 1 abats = 4 appâts, ou 1 filet de poisson cru = 2 appâts.
- Les listes d'appâts sont des tags modifiables par datapack :
  `citizenchasse:fish_bait` et `citizenchasse:rabbit_bait`.

## Cuisson de la viande

- **Viandes rouges** (bœuf, mouton, gibier) : 4 cuissons, chacune avec son bonus.

| Cuisson | Nourrit | Bonus |
|---|---|---|
| Bleu | 60 % | Force I (1 min) |
| Saignant | 80 % | Vitesse I (1 min 30) |
| À point | 100 % | Régénération I (10 s) |
| Bien cuit | 90 % | Absorption I (2 min) |

- **Porc, poulet, lapin** (et filets de poisson) : toujours bien cuits. Mangés crus : intoxication (poison + faim).
- Le bœuf et le mouton ne se cuisent plus au four classique, au fumoir ni au feu de camp.

**Grill à feu de bois** : on l'allume avec du bois (bûches, planches, dalles, bâtons, charbon de bois),
on pose jusqu'à 4 morceaux de viande crue, et on les retire (clic droit sur le morceau) au bon moment.
En visant un morceau, sa cuisson s'affiche au-dessus. Par défaut : bleu à 15 s, saignant à 25 s,
à point à 35 s, bien cuit à 45 s, carbonisé à 65 s.

**Four à bois** : se charge en bois. Chaque passage (10 s) avance la cuisson d'un cran :
cru → bleu → saignant → à point → bien cuit. Les viandes blanches et les filets cuisent en un passage.

## Valeurs nutritives

| Aliment | Barre de faim |
|---|---|
| Bœuf cuit | 5 cuisses (nourrit bien) |
| Filet de poisson cuit (cabillaud, saumon, autre) | 4 cuisses |
| Poulet cuit | 3 cuisses (bof) |

## Règles de viande

- Poids minimum de toute bête : **30 kg**.
- **2 morceaux** au poids minimum, puis **+1 morceau par tranche de 2 kg** au-dessus.
  Exemple : mouton de 41 kg = 2 + 5 = 7 morceaux ; vache de 72 kg = 2 + 21 = 23 morceaux.
- Les gros poids sont rares : avec le réglage par défaut, la moitié des bêtes sont dans le premier huitième de leur fourchette.
- La viande donnée est celle de l'animal (bœuf, porc, mouton, poulet, lapin...). Les animaux sans viande en vanilla
  (cheval, lama, loup, ours polaire...) donnent de la **viande de gibier** (cuisson : four, fumoir, feu de camp).
- Fonctionne avec **tous les animaux**, y compris ceux d'autres mods (poids calculé selon leur taille s'ils ne sont pas dans la liste).
  Exclus : les bébés, les morts-vivants (cheval squelette/zombie) et les abeilles.

## Fourchettes de poids par défaut (kg)

| Animal | Poids | Animal | Poids |
|---|---|---|---|
| Poulet | 30–34 | Cochon | 40–110 |
| Lapin | 30–33 | Vache / Champimeuh | 60–150 |
| Renard | 30–38 | Lama | 70–140 |
| Loup | 32–55 | Âne | 80–160 |
| Chèvre | 32–60 | Mule | 100–200 |
| Mouton | 35–75 | Cheval | 120–250 |
| Tortue | 35–90 | Ours polaire | 120–250 |
| Hoglin | 120–220 | Dromadaire | 150–260 |
| Panda | 80–160 | Renifleur | 200–400 |

## Configuration (à chaud)

Fichier créé au premier lancement : `world/serverconfig/citizenchasse-server.toml`
(sur BoxToPlay, via FTP dans le dossier du monde). Rechargé automatiquement quand on l'enregistre.

- `minWeight` (30), `basePieces` (2), `kgPerExtraPiece` (2), `rarityExponent` (3)
- `species` : liste `"id;min;max"`, par ex. `"minecraft:sheep;35;75"`
- `excluded` : animaux qui gardent le comportement vanilla
- `kgPerCut` (25), `kgPerOffal` (50), `knifeCooldownTicks` (10)
- `lifetimeMinutes` (30, 0 = jamais)
- Pêche : `netUses` (64), `netMinSeconds`/`netMaxSeconds` (60/180), `netMinWater` (12),
  `rodMinSeconds`/`rodMaxSeconds` (40/120), `rodMinWater` (8), `codFillets` (2), `salmonFillets` (3), `otherFillets` (1)
- Cuisson : `grillBleu` (15), `grillSaignant` (25), `grillAPoint` (35), `grillBienCuit` (45),
  `grillCarbonise` (65), `grillViandeBlanche` (30), `fourSecondes` (10)
- Piège : `trapUses` (32), `trapMinSeconds`/`trapMaxSeconds` (120/300), `trapQuietRadius` (6, 0 = désactivé)

## Recettes

- **Couteau** : lingot de fer en haut à droite, bâton en bas à gauche (diagonale).
- **Table de boucher** : 3 dalles de bois en haut ; bûche, lingot de fer, bûche au milieu ; bûche, vide, bûche en bas.
- **Couteau à fileter** : 2 lingots de fer en diagonale (en haut à droite, au centre), bâton en bas à gauche.
- **Table de poissonnier** : 3 dalles de bois en haut ; bûche, poisson, bûche au milieu ; bûche, vide, bûche en bas.
- **Filet de pêche** : 7 ficelles (`S S` / `SSS` / `S S`).
- **Support de canne (2 places)** : bâton, vide, bâton en haut ; 3 dalles de bois en dessous.
- **Support de canne (4 places)** : 2 supports de 2 places (sans forme).
- **Piège à lapin** : bâton, barreaux de fer, bâton en haut ; bâton, vide, bâton au milieu ; 3 dalles de bois en bas.
- **Appât à poisson** : 1 abats (sans forme) = 4 appâts.
- **Grill à feu de bois** : 3 barreaux de fer en haut ; pierre, vide, pierre au milieu ; 3 pierres en bas.
- **Four à bois** : 8 blocs de briques en anneau (centre vide).

## Compiler

Sur un PC avec Java 21 (Temurin) :

```
gradlew build
```

Le JAR sort dans `build/libs/citizenchasse-1.3.0.jar`. Tester en local : `gradlew runClient`.
