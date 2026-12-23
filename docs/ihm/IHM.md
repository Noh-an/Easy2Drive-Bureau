# Interfaces (IHM) d'Easy2Drive Gestion

Ce document décrit les interfaces homme-machine (IHM) de l'application : le principe des deux IHM et de la bascule, chaque écran, la direction artistique, le fonctionnement du planning et la marche à suivre pour faire évoluer l'interface. Il se termine par le journal des modifications.

- Retour au [README](../../README.md) · [Architecture](../architecture/ARCHITECTURE.md) · [Règles de gestion](../regles-gestion/REGLES-GESTION.md) · [Tests](../tests/TESTS.md)
- Prompt de mise en place de l'IHM : [src/main/java/fr/easy2drive/gestion/view/CLAUDE.md](../../src/main/java/fr/easy2drive/gestion/view/CLAUDE.md)

Captures réalisées avec des données de test, fenêtre de 1360 × 860.

## Sommaire

1. [Principe : deux IHM, un seul code métier](#1-principe--deux-ihm-un-seul-code-métier)
2. [La bascule entre les IHM](#2-la-bascule-entre-les-ihm)
3. [Organisation des fichiers](#3-organisation-des-fichiers)
4. [Les écrans de l'IHM moderne](#4-les-écrans-de-lihm-moderne)
5. [Les écrans de l'IHM classique](#5-les-écrans-de-lihm-classique)
6. [Direction artistique](#6-direction-artistique)
7. [Le planning : fonctionnement de la grille](#7-le-planning--fonctionnement-de-la-grille)
8. [Faire évoluer l'interface](#8-faire-évoluer-linterface)
9. [Choix, limites et pistes](#9-choix-limites-et-pistes)
10. [Journal des modifications](#10-journal-des-modifications)
11. [Vérification](#11-vérification)

---

## 1. Principe : deux IHM, un seul code métier

L'application propose **deux interfaces complètes** :

- l'**IHM classique**, issue de la reprise de l'espace Pro PHP : composants JavaFX standard, sans mise en forme ;
- l'**IHM moderne**, construite d'après les maquettes : menu latéral, cartes, planning en grille, thème AtlantaFX.

L'utilisateur passe de l'une à l'autre **en un clic, sans être déconnecté**.

C'est possible grâce au découpage du projet : les vues ne contiennent aucune règle métier. Elles appellent les services, qui vérifient les droits, appliquent les règles et passent par les DAO pour le SQL. On peut donc remplacer toute la couche d'affichage sans toucher au reste : c'est l'intérêt du modèle MVC.

```
          IHM classique                       IHM moderne
          view/classique/                     view/moderne/
          IhmClassique                        IhmModerne
                     \                       /
                      ▼                     ▼
           service/   droits, règles, transactions     ← commun
           dao/       requêtes SQL                     ← commun
           model/, session/, config/                   ← commun
                              │
                              ▼
                       MySQL devdb
```

Conséquences :
- **une règle de gestion n'est écrite qu'une fois** (dans le service) et s'applique dans les deux IHM, avec les mêmes messages d'erreur ;
- **les tests JUnit portent sur les services** et valent donc pour les deux IHM ;
- les deux IHM offrent **les mêmes fonctions** ; seule la présentation change.

---

## 2. La bascule entre les IHM

### Le contrat `Ihm`

`view/Ihm.java` est l'interface Java que chaque IHM implémente :

| Méthode | Rôle | Classique | Moderne |
|---|---|---|---|
| `code()` | Identifiant mémorisé dans les préférences | `classique` | `moderne` |
| `libelleBascule()` | Texte du bouton qui mène à l'autre IHM | « Nouvelle interface » | « Interface classique » |
| `largeur()`, `hauteur()` | Taille de fenêtre au démarrage | 1000 × 720 | 1360 × 860 |
| `appliquerTheme(Scene)` | Thème de l'IHM | Modena (JavaFX par défaut), aucune feuille | AtlantaFX PrimerLight + `css/easy2drive.css` + polices Inter |
| `ecranConnexion(App)` | Écran de connexion | `LoginView` | `ConnexionModerne` |
| `ecranPrincipal(App)` | Écran une fois connecté | `MainView` | `CadreModerne` |

### Le déroulement

1. **Au démarrage**, `App` lit la préférence `ihm` du poste (`java.util.prefs.Preferences`). Sans préférence, l'IHM moderne est choisie.
2. **Au clic sur le bouton de bascule**, `App.basculerIhm()` :
   - prend l'autre IHM et enregistre son code dans les préférences ;
   - réaffiche l'écran de connexion si personne n'est connecté, sinon l'écran principal ;
   - applique le thème de la nouvelle IHM à la nouvelle scène, en gardant la taille de la fenêtre.
3. **La session n'est pas touchée** : `Session` ne dépend pas de l'affichage, l'utilisateur reste connecté.
4. Les boîtes de dialogue (`Alertes`) reçoivent la feuille de style de l'IHM courante (`Alertes.setFeuilleDeStyle`, appelé par `appliquerTheme`).

### Où se trouve le bouton

| IHM | Écran de connexion | Une fois connecté |
|---|---|---|
| Classique | Bouton « Nouvelle interface » sous le formulaire | Bouton « Nouvelle interface » dans la barre du haut |
| Moderne | Lien « Interface classique » sous la carte | Entrée « Interface classique » en bas du menu latéral |

---

## 3. Organisation des fichiers

```
src/main/java/fr/easy2drive/gestion/
├── App.java                     IHM courante, bascule, préférence
├── view/
│   ├── CLAUDE.md                prompt de l'IHM
│   ├── Ihm.java                 contrat d'une IHM
│   ├── Formats.java             dates, heures, durées en français (communes aux deux IHM)
│   ├── classique/               IHM classique
│   │   ├── IhmClassique, LoginView, MainView, AccueilView, ProfilView,
│   │   │   UpdateProfilView, RenouvellementView           écrans d'origine
│   │   ├── GestionOngletsView                             page Gestion en onglets
│   │   ├── TableauDeBordView, PlanningView, RechercheView nouvelles fonctions
│   │   └── LeconView, GestionView, UtilisateurFormView    leçons, élèves, formateurs
│   └── moderne/                 IHM moderne
│       ├── IhmModerne           thème, polices
│       ├── ConnexionModerne, CadreModerne, AccueilModerne, ProfilModerne
│       ├── GestionModerne       page Gestion et ses onglets
│       ├── TableauDeBordModerne
│       ├── PlanningModerne, GrilleHoraire, MiniCalendrier, FormulaireLecon
│       ├── RechercheModerne, UtilisateursModerne
│       └── Ui, Logo             fabriques de composants, logo
└── util/Alertes.java            boîtes de dialogue, stylées selon l'IHM

src/main/resources/
├── css/easy2drive.css           TOUTES les couleurs et styles de l'IHM moderne
├── fonts/Inter-*.ttf            police Inter (Regular, Medium, SemiBold, Bold) + licence OFL
└── images/easy2drive-logo.svg   logo
```

Dépendances ajoutées au `pom.xml` : `io.github.mkpaz:atlantafx-base:2.0.1`, `org.kordamp.ikonli:ikonli-javafx:12.3.1`, `org.kordamp.ikonli:ikonli-feather-pack:12.3.1`.

---

## 4. Les écrans de l'IHM moderne

### 4.1 Connexion : `ConnexionModerne`

![Connexion](captures/01-connexion.png)

Carte centrée avec le logo, login, mot de passe, message d'erreur, bouton « Se connecter » (touche Entrée), lien vers l'IHM classique. Même service que la classique (`AuthService.connecter`).

### 4.2 Cadre et menu latéral : `CadreModerne`

Présent sur tous les écrans une fois connecté :
- en haut, le logo ;
- **Accueil**, **Gestion** (Directeur uniquement), **Mon profil** ; l'entrée active est surlignée ;
- en bas, **Interface classique**, **Déconnexion** et une carte avec le nom, le rôle et l'auto-école.

Au démarrage : si le mot de passe a expiré, seul le changement de mot de passe est accessible (navigation bloquée) ; sinon le Directeur arrive sur **Gestion > Tableau de bord** (exigence 4 : synthèse à l'ouverture), les autres rôles sur l'Accueil.

### 4.3 Page Gestion : `GestionModerne`

Regroupe toutes les fonctions du Directeur. En haut à droite, un sélecteur en pastilles : **Tableau de bord · Planning · Recherche · Élèves · Formateurs**. Les onglets communiquent entre eux :

| Action | Résultat |
|---|---|
| Double clic sur une leçon (tableau de bord, recherche) | Ouvre la leçon dans le planning, vue Jour, fiche affichée |
| « Voir le planning » sur un élève ou un formateur | Ouvre le planning de la semaine filtré sur cette personne |

Le planning garde sa date, sa vue et ses filtres quand on change d'onglet.

### 4.4 Tableau de bord : `TableauDeBordModerne`

![Tableau de bord](captures/02-tableau-de-bord.png)

- Date du jour et bouton « Actualiser » (les indicateurs sont recalculés à chaque ouverture et sur ce bouton).
- **4 indicateurs** : leçons aujourd'hui, prochaines leçons, élèves sans référent, anomalies. Les deux derniers passent en rouge quand ils ne sont pas à zéro.
- **5 listes** : leçons du jour, anomalies et dossiers à traiter, prochaines leçons, élèves sans formateur référent, élèves sans leçon depuis au moins 30 jours.

Règles de calcul : [REGLES-GESTION.md, RP-11](../regles-gestion/REGLES-GESTION.md#rp-11--tableau-de-bord-fait).

### 4.5 Planning, vue Semaine : `PlanningModerne` + `GrilleHoraire`

![Planning, vue Semaine](captures/03-planning-semaine.png)

- **Barre d'outils** : titre et résumé de la période ; navigation **‹ Aujourd'hui ›** ; sélecteur **Jour / Semaine** ; bouton **Ajouter une leçon**.
- **Filtres « Planning de : »** élève et/ou formateur, et « Effacer les filtres » : c'est ainsi qu'on consulte le planning d'un élève ou d'un formateur.
- **Grille** du lundi au samedi, de 7h à 20h. Le jour actuel est mis en évidence (nom en couleur, numéro dans un cercle) et une ligne indique l'heure actuelle.
- **Bloc de leçon** : élève, horaire, formateur ; une couleur par formateur ; infobulle avec le détail complet (utile quand plusieurs leçons simultanées rendent les blocs étroits).
- **Clic sur une leçon** : ouverture dans la vue Jour. **Clic sur un créneau libre** : fenêtre de saisie pré-remplie avec ce jour et cette heure (arrondie à la demi-heure).

### 4.6 Planning, vue Jour

![Planning, vue Jour](captures/04-planning-jour.png)

- À gauche, la grille de la journée ; un clic sur une leçon la sélectionne (bordure accentuée).
- À droite :
  - **mini-calendrier** du mois : jours avec leçons teintés, jour actuel cerclé, jour affiché en couleur principale ; un clic ouvre ce jour ; flèches pour changer de mois ;
  - **fiche de la leçon** : élève, formateur, date, horaire, durée, boutons **Modifier** (fenêtre de saisie) et **Supprimer** (confirmation, puis annulation de la leçon).

### 4.7 Fenêtre « Ajouter / modifier une leçon » : `FormulaireLecon`

Fenêtre modale : **Élève**, **Jour**, **Début** (par pas de 15 min, de 7h à 19h45), **Durée** (30 min à 3 h), **Formateur**.

- La liste des formateurs ne contient **que les formateurs disponibles** sur le créneau (RG-03) ; elle se recalcule dès que le jour, le début ou la durée change, avec le nombre de formateurs disponibles.
- À l'enregistrement, le service refait le contrôle des chevauchements (RG-01, RG-02). En cas de refus, **le motif s'affiche dans la fenêtre, qui reste ouverte** pour corriger.
- Une leçon saisie ailleurs à une heure hors grille (9h10 par exemple) garde son heure : elle est ajoutée à la liste.

### 4.8 Recherche : `RechercheModerne`

![Recherche](captures/05-recherche.png)

Critères : élève, formateur, du, au (tous facultatifs, par défaut « à partir d'aujourd'hui »). Résultats triés par date, nombre de leçons trouvées, bouton « Ouvrir dans le planning » ou double clic.

### 4.9 Élèves / Formateurs : `UtilisateursModerne`

![Élèves](captures/06-eleves.png)

![Formateurs](captures/09-formateurs.png)

- Champ de recherche instantanée (nom, prénom, email).
- Colonnes :
  - **élèves** : nom, prénom, email, **formateur référent** (« Non assigné » s'il n'y en a pas) et email du formateur ;
  - **formateurs** : nom, prénom, email, numéro d'autorisation, **nombre d'élèves** et **élèves assignés**.

  Les élèves archivés n'apparaissent pas et ne sont pas comptés. Les informations croisées viennent de `EleveDao.listerParAutoEcole` et `FormateurDao.listerParAutoEcole`, comme dans l'IHM classique.
- Bouton **Inscrire un élève** / **Ajouter un formateur** : fenêtre de saisie (mêmes champs et contrôles que l'IHM classique).
- Sur la ligne sélectionnée :
  - **Voir le planning** ;
  - **Modifier** (ou double clic) ;
  - **Archiver** (élèves seulement, avec confirmation) ;
  - **Supprimer** (confirmation qui rappelle les conséquences : leçons supprimées, élèves détachés pour un formateur).
- **Élèves : sélecteur Actifs / Archivés** à côté de la recherche. La vue **Archivés** affiche nom, prénom, email, formateur référent, date d'archivage et nombre de leçons, avec les boutons **Réactiver** et **Supprimer**. Fonctionnement de l'archivage : [ARCHIVAGE.md](../archivage/ARCHIVAGE.md).

![Élèves archivés](captures/10-eleves-archives.png)

### 4.10 Mon profil : `ProfilModerne`

![Mon profil](captures/07-profil.png)

Deux cartes : **Mes informations** (prénom, nom, email ; le nom dans le menu est mis à jour) et **Mot de passe** (règle de complexité rappelée, jauge de force, confirmation). Si le mot de passe a expiré, un bandeau d'alerte s'affiche et seule la carte Mot de passe est proposée.

### 4.11 Accueil : `AccueilModerne`

« Bonjour, Prénom », date du jour, carte selon le rôle ; pour le Directeur, bouton « Ouvrir la gestion ».

---

## 5. Les écrans de l'IHM classique

![IHM classique, page Gestion](captures/08-classique-gestion.png)

Les écrans d'origine (connexion, accueil, profil, renouvellement) sont inchangés, à l'exception du bouton « Nouvelle interface ». La barre du haut contient Accueil, Mon profil, Gestion (Directeur), Déconnexion et la bascule.

La page **Gestion** (`GestionOngletsView`) offre les mêmes fonctions que l'IHM moderne, en version simple :

| Onglet | Contenu |
|---|---|
| Tableau de bord | Les 5 listes, en tableaux, avec leur nombre ; « Actualiser » |
| Planning | Mode « Leçons d'une journée » (date, jour précédent / suivant), « Planning d'un élève » ou « Planning d'un formateur » (prochaines leçons) |
| Recherche | Élève, formateur, du, au ; résultats en tableau |
| Leçons | Liste, ajout, modification, suppression ; bouton **« Formateurs disponibles sur ce créneau »** (RG-03) et « Tous les formateurs » |
| Élèves et formateurs | Écran d'origine (filtre, modifier, supprimer, inscrire). Le filtre propose aussi **Élèves archivés**. Colonnes du formateur référent pour les élèves, du nombre et des noms d'élèves pour les formateurs. Boutons **Archiver** (élèves) et **Réactiver** (élèves archivés). |

![IHM classique, élèves archivés](captures/11-classique-archives.png)

---

## 6. Direction artistique

### 6.1 Règle d'or

**Aucune couleur dans le code Java.** Toutes les couleurs sont des variables de `src/main/resources/css/easy2drive.css`. Le Java ne fait qu'ajouter des classes CSS (`getStyleClass().add(...)`).

### 6.2 Palette

| Variable | Valeur | Usage |
|---|---|---|
| `-e2d-principale` | `#9293e7` | Boutons principaux, leçon sélectionnée, jour actuel, jour choisi du mini-calendrier |
| `-e2d-principale-survol` | `#8384e0` | Survol des boutons principaux |
| `-e2d-fond` | `#f0f2fd` | Fond des pages, jours avec leçons |
| `-e2d-surface` | `#ffffff` | Cartes, menu latéral, grille |
| `-e2d-texte` | `#1c1d4a` | Texte principal (aussi sur les boutons principaux, pour le contraste) |
| `-e2d-texte-secondaire` | `#5f6180` | Sous-titres, libellés, icônes au repos |
| `-e2d-accent` | `#3d3ea3` | Entrée de menu active, ligne de l'heure actuelle, leçon sélectionnée, liens |
| `-e2d-clair` | `#dcdcf8` | Fond de l'entrée active, onglet sélectionné, badges |
| `-e2d-survol` | `#e8e9fb` | Survol des entrées et boutons secondaires |
| `-e2d-bordure` | `#e2e4f6` | Bordures, lignes de la grille |
| `-e2d-danger` / `-e2d-danger-clair` | `#a3263a` / `#f8e3e6` | Supprimer, erreurs, indicateurs en alerte |
| `-e2d-logo-chiffre` | `#5b5cc4` | Le « 2 » du logo |
| `-e2d-texte-inverse` | `#ffffff` | Texte sur le style de formateur le plus foncé |

**AtlantaFX** : ses variables (`-color-accent-emphasis`, `-color-fg-default`, `-color-border-default`, `-color-danger-fg`…) sont redirigées vers cette palette dans `.root`. Les composants standard (champs, listes, tableaux, sélecteurs de date) suivent ainsi la charte sans style supplémentaire.

### 6.3 Une couleur par formateur

Six styles, `.formateur-0` à `.formateur-5` : principale pleine, claire, blanche à bordure principale, lavande, très claire à bordure accent, accent foncé à texte blanc. Les formateurs de l'auto-école reçoivent ces styles **dans l'ordre de leur identifiant** (`Ui.definirFormateurs`, `Ui.classeFormateur`) : deux formateurs n'ont la même couleur qu'au-delà de six. La même couleur est reprise par la pastille de la fiche de leçon.

### 6.4 Typographie et formes

| Élément | Règle |
|---|---|
| Police | **Inter** embarquée (`fonts/`, licence OFL), chargée par `IhmModerne` ; Regular, Medium, SemiBold, Bold |
| Tailles | Texte 14 px ; titre de page 30 px gras ; titre de section 22 px gras ; titres de carte 17 px demi-gras |
| Coins arrondis | 10 px (champs, blocs de leçon, entrées de menu), 12 px (boutons, sélecteurs), 16 px (cartes, grille), 20 px (carte de connexion) |
| Zones cliquables | Au moins **44 px** de haut (boutons, entrées de menu, champs, jours du mini-calendrier : 40 px dans une grille de 44) |
| Icônes | Ikonli, pack **Feather** (trait fin, cohérent avec les maquettes) |

### 6.5 Classes CSS disponibles

| Classe | Composant |
|---|---|
| `titre-page`, `titre-section`, `sous-titre`, `texte-secondaire`, `texte-fort`, `message-erreur` | Textes |
| `carte`, `carte-titre`, `indicateur`, `indicateur-valeur`, `indicateur-libelle`, `badge`, `bandeau-alerte`, `bandeau-info` | Cartes et indicateurs |
| `barre-laterale`, `nav-item` (+ `actif`), `utilisateur-connecte` | Menu latéral |
| `bouton-principal`, `bouton-secondaire`, `bouton-danger`, `bouton-icone`, `bouton-lien` | Boutons |
| `segments`, `segment`, `navigation-periode`, `bouton-aujourdhui` | Sélecteurs en pastilles, navigation ‹ Aujourd'hui › |
| `libelle-champ` | Libellé au-dessus d'un champ |
| `grille`, `entete-jour` (+ `aujourdhui`), `jour-nom`, `jour-numero`, `libelle-heure`, `ligne-heure`, `colonne-jour`, `ligne-maintenant`, `point-maintenant` | Grille du planning |
| `bloc-lecon` (+ `selectionnee`), `bloc-titre`, `bloc-detail`, `formateur-0` à `formateur-5`, `pastille` | Leçons |
| `mini-calendrier`, `jour` (+ `avec-lecon`, `aujourdhui`, `selectionne`), `entete-semaine` | Mini-calendrier |
| `fiche-titre`, `fiche-libelle`, `fiche-valeur` | Fiche de la leçon |
| `carte-connexion` | Écran de connexion |
| `logo-anneau`, `logo-branches`, `logo-moyeu`, `logo-texte`, `logo-chiffre` | Logo |

### 6.6 Le logo

JavaFX n'affiche pas un fichier SVG. `Logo` lit `images/easy2drive-logo.svg` et le reconstruit en formes JavaFX : le volant (anneau, branches, moyeu) et les tracés du texte. **Les couleurs du fichier ne sont pas reprises** : chaque forme reçoit une classe `logo-…`. `Logo.complet(hauteur)` donne le logo entier, `Logo.icone(taille)` le volant seul.

### 6.7 Fabriques de composants (`Ui`)

Pour rester cohérent, les écrans modernes construisent leurs éléments par `Ui` : `label`, `bouton(texte, classe, icône)`, `boutonIcone`, `carte(titre, contenu…)`, `champ(libellé, contrôle)`, `entete(titre, sous-titre, actions…)`, `colonne` (tableaux), `filtre` (liste « Tous les … » + personnes), `classeFormateur`.

---

## 7. Le planning : fonctionnement de la grille

`GrilleHoraire` sert aux vues Semaine (6 colonnes) et Jour (1 colonne). Elle est **faite maison** plutôt qu'avec CalendarFX : rendu identique aux maquettes, et toute création ou modification passe obligatoirement par le service et son contrôle des chevauchements.

| Constante | Valeur | Rôle |
|---|---|---|
| `HEURE_DEBUT`, `HEURE_FIN` | 7, 20 | Plage affichée |
| `PX_MINUTE` | 1,2 | Hauteur d'une minute (une heure = 72 px) |
| `PAS_CRENEAU` | 30 | Arrondi d'un clic sur un créneau libre |

- **Position d'un bloc** : `y = (minutes depuis 7h) × PX_MINUTE`, `hauteur = durée × PX_MINUTE` (minimum 18 px). Les blocs sont positionnés par la colonne elle-même (`layoutChildren`), donc ils suivent la largeur de la fenêtre.
- **Leçons simultanées** (formateurs différents à la même heure) : `GrilleHoraire.couloirs` répartit les leçons d'un jour en couloirs côte à côte. Les leçons qui se recouvrent forment un groupe, et chaque leçon du groupe prend une largeur de `1 / nombre de couloirs`.
- **Ligne de l'heure actuelle** : affichée dans la colonne d'aujourd'hui entre 7h et 20h, recalculée chaque minute (minuterie arrêtée quand la grille quitte l'écran).
- **Ouverture** : la grille défile jusqu'à 8h, ou jusqu'à la leçon sélectionnée.
- **Données** : une seule requête par affichage, `LeconService.rechercher(du, au, élève, formateur)`. Le mini-calendrier en fait une par mois affiché.

---

## 8. Faire évoluer l'interface

### Ajouter un écran ou une fonction

1. Le service (et ses tests) d'abord : une IHM n'appelle que des services.
2. La vue **dans les deux IHM** :
   - `view/classique/` : composants standard, sans style ;
   - `view/moderne/` : composants construits par `Ui`, styles par classes CSS.
3. L'accès dans chaque IHM : onglet de `GestionOngletsView` et de `GestionModerne`, ou entrée de `MainView` et de `CadreModerne`.
4. Les nouveaux styles dans `easy2drive.css` uniquement, avec des variables `-e2d-…` existantes ou nouvelles.
5. Vérification visuelle (§11), puis documentation : ce fichier, le README, et si besoin les règles de gestion.

### Changer une couleur ou la charte

Modifier la variable dans `.root` de `easy2drive.css` : tous les écrans modernes suivent. Ne jamais écrire `#…` dans le Java.

### Ajouter une IHM

Créer un paquet `view/xxx/` avec une classe qui implémente `Ihm`, puis l'ajouter au choix dans `App` (démarrage et `basculerIhm`).

---

## 9. Choix, limites et pistes

| Sujet | Choix retenu | Raison / piste |
|---|---|---|
| Organisation | Toutes les fonctions dans la page Gestion, en onglets | Décision du 2026-11-17 |
| Calendrier | Grille faite maison, pas CalendarFX | Rendu fidèle aux maquettes ; contrôle des chevauchements garanti |
| Base de données | Aucune modification ; une leçon = élève, formateur, date, début, durée | Suffit au cahier des charges. Type, statut, véhicule, lieu, récurrence : évolutions possibles |
| Vue Mois | Non proposée | Hors cahier des charges ; aucun bouton factice |
| Glisser-déposer | Non : on déplace une leçon par « Modifier » | Garantit le passage par la fenêtre de saisie et ses contrôles |
| Semaine affichée | Lundi à samedi, 7h–20h | Les leçons du dimanche n'apparaissent pas dans la grille (mais dans la recherche) |
| Créneaux de saisie | Pas de 15 min, durées de 30 min à 3 h | Ajustable dans `FormulaireLecon` |
| Formateurs et élèves | Rôles Formateur et Élève : Accueil et profil seulement | Un planning personnel pourra être ajouté |
| Fiche élève, état de formation | Non traités ici | En cours dans l'équipe |
| Fenêtres de saisie | Vérifiées en recette manuelle | Scénarios M-11 et M-13 de [TESTS.md](../tests/TESTS.md#6-recette-manuelle-sur-la-vraie-base) |

---

## 10. Journal des modifications

| Étape | Contenu | Principaux fichiers |
|---|---|---|
| Socle IHM | Contrat `Ihm`, vues d'origine regroupées dans `view/classique/`, bascule entre les deux IHM et mémorisation du choix | `view/Ihm`, `view/classique/IhmClassique`, `App`, `LoginView`, `MainView` |
| Thème et visuel | AtlantaFX, Ikonli, police Inter, feuille CSS, logo, connexion, menu latéral, accueil, profil | `pom.xml`, `css/easy2drive.css`, `fonts/`, `images/`, `IhmModerne`, `ConnexionModerne`, `CadreModerne`, `AccueilModerne`, `ProfilModerne`, `Ui`, `Logo`, `Alertes` |
| Page Gestion | Regroupement des fonctions en onglets dans les deux IHM | `GestionModerne`, `GestionOngletsView` |
| Écrans du tableau de bord | Indicateurs et listes | `TableauDeBordModerne`, `TableauDeBordView` |
| Écrans du planning | Grille Semaine et Jour, mini-calendrier, fiche de la leçon, fenêtre de saisie ; planning en tableau (classique) | `PlanningModerne`, `GrilleHoraire`, `MiniCalendrier`, `FormulaireLecon`, `PlanningView`, `LeconView` |
| Écrans de recherche | Onglet Recherche dans les deux IHM | `RechercheModerne`, `RechercheView` |
| Écrans élèves et formateurs | Recherche par nom, inscription, modification, suppression, archivage, accès au planning, formateur référent, élèves suivis | `UtilisateursModerne`, `GestionView` |
| Ajustements visuels | Commandes du planning, couleurs des formateurs, infobulles, colonnes et dates des tableaux, défilement de la vue Jour | `PlanningModerne`, `Ui`, `GrilleHoraire`, `TableauDeBordModerne`, `Formats` |

---

## 11. Vérification

| Vérification | Comment | Résultat |
|---|---|---|
| Règles et données | `mvnw test` (151 tests sur les services, communs aux deux IHM) | 0 échec |
| Rendu des écrans | Chaque écran affiché avec les données de test, à la taille 1360 × 860 | Captures de ce document |
| Fenêtres de saisie et bascule | Recette manuelle, scénarios M-11 à M-17 de [TESTS.md](../tests/TESTS.md#6-recette-manuelle-sur-la-vraie-base) | À dérouler sur la vraie base |
