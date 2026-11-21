# Geria-Thon : cartes bonus et malus

Documentation de la version 1 du système (5 cartes). Jeu de la Volcano Game Jam, thème « Generation ».

## 1. Principe

Quand le héros bat le boss d'une map et franchit la porte de sortie, l'écran « A NEW GENERATION » propose **3 cartes** tirées au hasard. Le joueur en choisit **une**, puis la map suivante commence. Chaque carte contient **un bonus** et **un malus** : le héros gagne en puissance mais perd en souplesse, comme avec l'âge.

- **Choix :** flèches gauche / droite (ou Q / D), touches 1 à 3, puis Entrée ou Espace pour valider. Les touches sont ignorées pendant 0,6 s à l'ouverture, car Espace est aussi la touche d'attaque.
- **Pas de doublon :** une carte déjà choisie n'est plus proposée.
- **Cumul :** les effets se **multiplient** entre eux. Deux cartes qui touchent la même statistique se combinent.
- **Nombre de cartes par partie :** 3 au maximum (printemps vers été, été vers automne, automne vers hiver).
- **Vie :** elle est remise au maximum (modifié par les cartes) à chaque nouvelle map.

## 2. Statistiques de base du héros

| Statistique | Valeur de base |
|---|---|
| Vie maximale | 100 |
| Vitesse de marche | 200 px/s |
| Dégâts par coup | 1 (une larve a 3 de vie, le boss du printemps 30) |
| Invincibilité après un coup reçu | 0,5 s |
| Fenêtre pour enchaîner le combo | 0,3 s |
| Zone des coups 1 et 2 (carré) | 56 × 56 px |
| Zone du coup 3 (estoc) | 80 × 16 px |
| Durée d'un coup normal / d'un estoc | 0,4 s / 0,28 s |

## 3. Les 5 cartes

### Sword Mastery (maîtrise du sabre)

- **Bonus :** dégâts +30 %
- **Malus :** vitesse de marche -15 %
- **En jeu :** les dégâts valent 1,3 en moyenne. Comme ils sont des nombres entiers, le héros inflige 2 dégâts environ un coup sur trois, et 1 les autres fois. Le boss (30 de vie) tombe en 23 coups environ au lieu de 30. La vitesse de marche passe de 200 à 170 px/s.

### Short Breath (souffle court)

- **Bonus :** vitesse d'attaque +25 %
- **Malus :** vie maximale -20 %
- **En jeu :** un coup normal dure 0,32 s au lieu de 0,4 s, et l'estoc 0,22 s au lieu de 0,28 s. La zone de coup est active plus tôt et moins longtemps. La vie maximale passe de 100 à 80 : le héros survit à 8 coups ennemis de 10 dégâts au lieu de 10.

### Wisdom of Years (sagesse des ans)

- **Bonus :** fenêtre de combo +50 %
- **Malus :** vitesse de marche -10 %
- **En jeu :** après un coup, le joueur dispose de 0,45 s au lieu de 0,3 s pour appuyer de nouveau sur Espace et enchaîner coup, coup, estoc. Le combo est plus facile à réussir. La vitesse de marche passe de 200 à 180 px/s.

### Armor of Age (cuirasse de l'âge)

- **Bonus :** temps d'invincibilité ×2
- **Malus :** vie maximale -15 %
- **En jeu :** après un coup reçu, le héros ignore tous les dégâts pendant 1 s au lieu de 0,5 s (utile contre les groupes de larves et les projectiles). La vie maximale passe de 100 à 85.

### Steady Hands (mains sûres)

- **Bonus :** portée d'attaque +40 %
- **Malus :** vitesse d'attaque -20 %
- **En jeu :** le carré des coups 1 et 2 passe de 56 à 78 px de côté, et l'estoc de 80 × 16 à 112 × 22 px (visible en jaune avec F1). Les coups durent 0,5 s au lieu de 0,4 s pour un coup normal, et 0,35 s au lieu de 0,28 s pour l'estoc.

## 4. Récapitulatif

| Carte | Bonus | Malus |
|---|---|---|
| Sword Mastery | Dégâts +30 % | Vitesse de marche -15 % |
| Short Breath | Vitesse d'attaque +25 % | Vie max -20 % |
| Wisdom of Years | Fenêtre de combo +50 % | Vitesse de marche -10 % |
| Armor of Age | Invincibilité ×2 | Vie max -15 % |
| Steady Hands | Portée d'attaque +40 % | Vitesse d'attaque -20 % |

## 5. Exemples de cumul

| Cartes choisies | Résultat |
|---|---|
| Sword Mastery + Wisdom of Years | Vitesse : 200 × 0,85 × 0,9 = 153 px/s. Dégâts +30 %. Combo plus facile à enchaîner. |
| Short Breath + Armor of Age | Vie max : 100 × 0,8 × 0,85 = 68. Invincibilité de 1 s. Attaque 25 % plus rapide. |
| Short Breath + Steady Hands | Vitesse d'attaque : 1,25 × 0,8 = 1 (les deux effets s'annulent). Portée +40 %. Vie max 80. |

## 6. Limites de la version 1

- Seules 5 cartes existent. Les cartes « Vieux loup », « Genoux fragiles » et « Vue basse » sont prévues pour la version 2.
- Les cartes ne sont pas affichées pendant le jeu, et l'écran de choix se joue au clavier uniquement.
- Les dégâts sont des entiers : un multiplicateur inférieur à 1 donnerait toujours 1 dégât au minimum.
- La porte de victoire de l'hiver n'est pas encore reliée à l'écran de choix.

---

*Valeurs tirées du code du jeu (`aging/ModifierDeck.java` et `entity/hero/Hero.java`). Document rédigé avec l'aide de Claude.*
