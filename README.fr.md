# Descrycraft Mix

**Minecraft: Java Edition 26.3 · NeoForge · Java 25**

[English](README.md) · [简体中文](README.zh-Hans.md) · [繁體中文](README.zh-Hant.md) · [Français](README.fr.md) · [Русский](README.ru.md)

Envoyez un drone de reconnaissance dans un canyon pour repérer une entrée de grotte, stationnez-le près d'une falaise et orientez sa caméra vers un coffre lointain. Avec les lunettes de pilotage, une grotte sombre révèle des contours bleus et violets. Appuyez sur **V** pour reprendre votre vue : le drone reste déployé. Appuyez sur **R** pour le récupérer.

[Télécharger le JAR Mix 1.0.0](https://github.com/NOVVLA/Descrycraft-Mix/releases/download/1.0.0/Descrycraft-1.0.0.jar) · [Toutes les recettes](docs/recipes.md) · [Commandes](#commandes-par-défaut) · [Modules](#guide-des-modules) · [FAQ](#faq)

<p align="center">
  <img src="docs/drone-preview-blue.png" width="48%" alt="Drone de reconnaissance à lumières cyan">
  <img src="docs/drone-preview-red.png" width="48%" alt="Drone explosif à lumières rouges">
</p>

## Installation

Placez `Descrycraft-1.0.0.jar` dans le dossier `mods` d'une instance **Minecraft 26.3 avec NeoForge**. En multijoueur, installez le même JAR sur le serveur et chez chaque joueur. Certains anciens builds de test portaient aussi le numéro 1.0.0 : remplacez-les et ne chargez pas les deux versions en même temps.

Ce guide concerne la [version Mix 1.0.0](https://github.com/NOVVLA/Descrycraft-Mix/releases/tag/1.0.0), compilée avec NeoForge 26.3.0.115. Consultez le [code source de cette version](https://github.com/NOVVLA/Descrycraft-Mix/tree/1.0.0) et la [branche de développement 26.3](https://github.com/NOVVLA/Descrycraft-Mix/tree/dev/Drone-Flight-Overhaul). Le code de jeu sur `main` correspond encore à l'ancienne version 1.21.1. Pour jouer, téléchargez le JAR, pas l'archive des sources.

## Premier vol

Commencez par un **drone de reconnaissance** et une **batterie en cuivre**. La télécommande, les lunettes et les modules ne sont pas indispensables au décollage.

1. **Fabriquez le châssis.** Placez un bloc de redstone au centre de la grille et un lingot de fer au-dessus, en dessous, à gauche et à droite. Pour une hélice, placez un lingot de fer entre deux pépites de fer ; fabriquez-en quatre.
2. **Assemblez le drone.** Placez le châssis au centre et une hélice dans chaque coin. Pour une batterie en cuivre, mettez trois lingots d'or sur la rangée du haut, puis cuivre, poudre de redstone, cuivre sur les deux rangées suivantes.
3. **Installez la batterie.** Tenez le drone dans la main principale et la batterie dans l'autre, puis faites Maj-clic droit dans l'air. Vérifiez la charge dans l'infobulle du drone.
4. **Déployez-le.** Clic droit sur le côté d'un bloc ordinaire pour le placer en vol stationnaire, ou clic droit dans l'air pour le lancer vers l'avant. Pour un premier essai, placez-le près de vous.
5. **Pilotez.** Appuyez sur **V** pour vous connecter. Orientez avec la souris, montez avec Espace et avancez avec **W**. Le drone continue brièvement sur sa lancée après le relâchement ; ralentissez avant une grotte.
6. **Récupérez-le.** Appuyez sur **R** et attendez environ trois secondes : le drone, ses accessoires et sa charge restante reviennent dans l'inventaire. Vous pouvez aussi vous approcher, libérer vos deux mains et faire Maj-clic droit.

**Sécurisez d'abord votre position.** En pilotage à distance, votre personnage reste sur place. Le drone voit devant lui, pas forcément les créatures qui approchent derrière vous.

## Commandes par défaut

Modifiez les conflits dans **Options → Contrôles → Raccourcis → Drone**. Les déplacements, la furtivité et le sprint utilisent vos raccourcis Minecraft habituels.

| Touche | Utilisation | Action |
| --- | --- | --- |
| **V** | Déconnecté ou en pilotage | Se connecter au drone disponible le plus proche ou quitter le pilotage. Un drone déconnecté reste déployé et consomme de l'énergie. |
| **G** | Déploiement rapide | Lance d'abord le drone sélectionné, sinon en cherche un dans l'inventaire. Sélectionnez-en un si vous en portez plusieurs. |
| **R** | Rappel à distance | Rappelle le drone piloté ou, sinon, la cible récupérable la plus proche. La formation revient ensemble. |
| **H** | Module Suivi installé | Active/désactive le suivi sans connexion ; le pilotage manuel reste prioritaire. |
| **Souris, W / S, A / D** | Vol normal | Orienter, avancer/reculer et se déplacer latéralement. Regarder vers le bas en appuyant sur W fait descendre le drone. |
| **Espace / Maj gauche** | Vol normal | Monter / descendre. En mode réacteur, augmenter / réduire les gaz. |
| **C** | Vol normal | Appui bref : tonneau ; maintenir : rotation continue ; relâcher : remise à plat. Maintenez C et appuyez sur Sprint pour accélérer le tonneau. |
| **Alt gauche / molette** | Vol normal avec nacelle optique | Maintenez Alt et bougez la souris pour orienter la caméra indépendamment ; relâchez pour la recentrer. La molette choisit 1×, 2×, 4× ou 8×. |
| **Clic droit** | En pilotage | Ouvre/ferme manuellement portes, trappes et barrières à environ 5 blocs devant le drone. Impossible d'ouvrir un coffre à distance. |
| **B** | Drone explosif en main principale, non connecté | Ouvre la roue d'équipement. Choisissez avec la souris ou la molette, clic gauche pour confirmer, clic droit pour annuler. |
| **Ctrl gauche** | Drone explosif en vol normal | Appuyez sur Sprint pour lancer une accélération. Indisponible avec passager, en mode réacteur ou pendant un tonneau accéléré. |
| **X** | Pilotage d'un drone explosif | Détonation manuelle. Indisponible avec passager ou pendant une accélération. |

## Choisir un drone

**Drone de reconnaissance (lumière cyan).** Marquage des créatures et cartographie du terrain intégrés. Portée de scan vers l'avant de 48 blocs par défaut, avec vérification des côtés et de l'arrière à courte portée. Idéal pour s'orienter, observer le terrain, repérer les conteneurs et créer des nuages de points. L'affichage indique direction, vitesse, hauteur, état, signal et batterie.

**Drone explosif (lumière rouge).** Ajoutez un bloc de redstone au milieu de la rangée supérieure de la recette du drone de reconnaissance. Il croise plus vite, mais ne dispose ni du scan ni de la cartographie et son image s'estompe plus tôt. L'explosion aérienne par défaut inflige brièvement des effets d'éclats et de suppression aux créatures proches. Les charges explosives et fumigènes sont deux options incompatibles. Le drone est consommé à la détonation et ne peut pas être récupéré.

Changer la charge avec **B** prend environ 10 secondes. Gardez le même objet dans la main principale : changer de raccourci d'inventaire annule l'opération. En Survie, l'accessoire demandé doit être dans l'inventaire ; celui qui est remplacé est rendu.

## Guide des modules

**Installation sur l'établi, activation dans l'interface portative.** Entourez une poudre de redstone de huit lingots de fer pour fabriquer l'établi de modules. Gardez drone et accessoires dans l'inventaire, ouvrez l'établi et choisissez le drone avec la molette. Clic gauche pour installer, clic droit pour retirer. Pour activer un module individuellement, tenez le drone sans batterie dans l'autre main et faites Maj-clic droit. Clic gauche pour activer/désactiver, clic droit pour retirer ; faites glisser le modèle pour le faire pivoter.

### Modules communs

| Module | Effet |
| --- | --- |
| Module de signal I | Porte la portée de commande par défaut de 64 à 96 blocs. |
| Module de signal II | Nécessite I. Les deux actifs, la portée atteint 128 blocs ; retirez II en premier. |
| Débridage de vitesse | Augmente d'au moins 20 % la vitesse de croisière normale ; relâchez plus tôt avant les virages. |
| Module de suivi | Appuyez sur H à pied pour suivre votre itinéraire ; appuyez de nouveau pour arrêter. |
| Contrôle longue portée | Porte la portée de commande à 1 024 blocs, sans cumul avec la portée de signal normale. Au-delà de 32 blocs, couleurs et fréquence d'image diminuent progressivement. |
| Module réacteur | Inclut le contrôle longue portée. Après installation d'une batterie, clic droit en tenant le drone pour le déployer et s'y connecter automatiquement. Souris pour orienter, Espace pour accélérer, Maj pour ralentir jusqu'au vol stationnaire. La nacelle ne bouge pas indépendamment en mode réacteur. Durabilité séparée ; une collision violente peut détruire le drone. |
| Harnais monoplace | Le propriétaire fait clic droit sur le drone déployé et alimenté pour monter à bord ; prévoyez de l'espace au-dessus. Appuyez sur V pour quitter, puis accroupissez-vous pour descendre lentement pendant environ cinq secondes. Rappel à distance impossible avec un passager. |

### Modules de reconnaissance

| Module | Effet |
| --- | --- |
| Renforcement de reconnaissance | Portée de scan des créatures de 48 à 72 blocs et champ de vision de 110° à 165° ; augmente aussi la portée de scan des conteneurs. |
| Marqueur de conteneurs | Marque les conteneurs visibles admissibles, comme coffres et tonneaux. Le renforcement n'est pas nécessaire. |
| Radar de menace | Recherche les menaces dans un rayon de 32 blocs autour du **joueur** ; l'alerte augmente à moins de 24 blocs. Orange : créatures ; rouge : autres joueurs. |
| Nacelle optique | Permet de regarder sur le côté sans tourner le drone. Sur une liaison standard, repousse les interférences vidéo d'environ 32 à 48 blocs. |
| Cartographie d'altitude | Profondeur vers le bas portée de 32 à 64 blocs et enregistrement de l'altitude. Les lunettes affichent aussi les échantillons de surface des cinq dernières secondes. |
| Gaussian Splatting | Nécessite la cartographie d'altitude. Une observation prolongée forme des contours en fausses couleurs, mais réduit fortement le relief de l'image vidéo lointaine. |

### Charges du drone explosif

| Charge | Différence avec l'explosion par défaut |
| --- | --- |
| Ogive explosive | Effet plus concentré, dans une zone plus petite, et davantage de blocs détruits. Les dégâts au terrain dépendent des règles du monde et de la protection des claims. |
| Ogive fumigène | Produit une fumée dense pendant environ 15 secondes, sans dégâts directs. Elle passe par les ouvertures et est bloquée par les murs. |

Désactiver un module prérequis désactive aussi ses dépendances. Réactivez-le d'abord, puis réactivez séparément le module dépendant. Dans les anciennes sauvegardes, placez seul l'ancien panneau de personnalisation ou panneau d'attaque dans la grille pour récupérer un châssis ; ils ne sont plus requis.

**Suggestions :** pour une première mine, combinez Nacelle optique et Marqueur de conteneurs ; pour cartographier une grotte, Cartographie d'altitude, Gaussian Splatting et lunettes ; pour explorer seul, Suivi et Radar de menace.

## Comprendre le terrain avec les lunettes

Portez les **lunettes de pilotage** dans l'emplacement de tête. En vol, la mini-carte suit le drone de reconnaissance piloté ; au sol, elle affiche le drone de reconnaissance qui transmet le plus proche. Les créatures marquées ont une flèche de direction et une trace d'environ 1,5 seconde.

- **Cartographie d'altitude seule :** échantillons sous la ligne de vue en cyan, au-dessus en ambre. Pratique pour repérer marches, toits et dénivelés.
- **Avec Gaussian Splatting :** échantillonne à 24 blocs autour du drone et jusqu'à 64 blocs devant la caméra. Les points proches sont plus denses ; une surface dans le champ s'accumule trois fois plus vite qu'en périphérie. Balayez lentement l'entrée, puis observez un mur pour relier les points en surfaces colorées et arêtes.
- **Ce n'est pas une carte en temps réel :** seule la première surface réellement vue est échantillonnée. Les contours déjà scannés restent visibles après avoir tourné, mais les pièces non observées derrière un mur n'apparaissent pas. Les contours durent environ trois minutes au maximum ; les échos orange, 1,5 seconde. Retirer les lunettes efface ces données.

**Pourquoi l'image devient-elle grise ?** Avec Gaussian Splatting, l'image reste colorée à moins de trois blocs de la caméra ; au-delà de quatre blocs, seules trois nuances de gris subsistent. Retirer les lunettes masque seulement le nuage de points. Pour retrouver la vidéo normale, récupérez le drone et désactivez Gaussian Splatting dans son interface.

## Télécommande et formations

Avec plusieurs drones, faites clic droit sur la **télécommande** pour en choisir un directement. La liste de gauche permet de sélectionner un drone ; à droite figurent charge, position et accessoires. Le nord est en haut ; molette pour zoomer, clic sur la carte pour déplacer son centre. Une carte vide signifie qu'aucune donnée n'a encore été relevée. La cartographie normale conserve les 512 dernières cellules de surface, même après récupération et redéploiement.

**Déployer plusieurs drones :** chaque caisse de lancement contient quatre drones ; un propriétaire peut empiler deux caisses. Clic droit avec un drone pour le ranger, mains vides pour en sortir un. Chargez chaque drone et laissez le dessus libre. À moins de 128 blocs, regardez la caisse avec une ligne de vue dégagée, ouvrez la télécommande et choisissez un drone ou tous. Un drone sans charge, bloqué à la sortie ou au-delà de la limite reste dans la caisse.

Les drones lancés depuis une même caisse forment automatiquement un groupe ; la limite par défaut est de huit drones déployés par joueur. Sélectionner un membre fait piloter le chef de groupe. Réglez l'écartement sur serré, normal ou large sous la carte. Chaque drone consomme sa propre énergie et peut heurter des obstacles. Si le chef quitte le groupe, connectez-vous à son remplaçant.

## FAQ

**Pourquoi une batterie en cuivre neuve affiche-t-elle 25 % ?** C'est sa charge maximale. Elle dure environ 2 min 30 ; une batterie au graphite environ 10 minutes. Le vol stationnaire consomme aussi de l'énergie. En vol normal, une batterie vide déclenche le rappel automatique.

**Comment changer la batterie ?** Drone en main, batterie neuve dans l'autre : Maj-clic droit dans l'air remplace la batterie et rend l'ancienne. Pour un drone déployé, Maj-clic droit avec une batterie retire d'abord celle déjà installée ; une batterie neuve n'est installée que si l'emplacement est vide.

**Connexion établie, mais écran brouillé et drone immobile ?** Vérifiez d'abord la batterie. Une image nette à proximité qui devient floue avec des commandes lentes indique généralement la limite de liaison. Rapprochez-vous ou installez un module de signal. Le contrôle longue portée prolonge la liaison sans garantir le chargement des chunks lointains.

**Le drone est détruit : que faire ?** Retrouvez l'épave ; son propriétaire peut la récupérer avec Maj-clic droit. Une détonation volontaire ne laisse pas de drone intact récupérable. Rappelez vos drones avant de changer de dimension.

**Mal des transports ?** Dans les options, ouvrez **Descrycraft Settings**. Essayez le mode confort, puis réduisez les mouvements de caméra et les interférences vidéo. Vous pouvez revenir aux commandes de vol classiques ou désactiver séparément instruments et rappels de touches.

<details>
<summary>Commandes et dépannage multijoueur</summary>

- `/descrycraft shake false` désactive les secousses pour vous. `true` les réactive ; sans argument, affiche l'état.
- `/descrycraft doorinteract false` désactive l'interaction avec les portes dans ce monde. `true` la réactive ; sans argument, affiche l'état.
- `/descrycraft dimension` affiche la dimension actuelle, la dernière enregistrée et l'état des drones.
- En cas d'incompatibilité à la connexion : cette version utilise le protocole réseau 9. Tous les joueurs doivent installer le même JAR officiel, pas seulement des fichiers portant le même nom.

</details>

---

Descrycraft Mix poursuit le développement de [Descrycraft par WHEVEN1924](https://github.com/WHEVEN1924/Descrycraft). Merci à l'auteur d'origine pour les modèles de drones et les bases du gameplay. Licence : [AGPL-3.0-only](LICENSE).
