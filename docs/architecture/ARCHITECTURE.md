# Architecture d'Easy2Drive Gestion

Ce document explique comment le projet est organisé, comment une action de l'utilisateur traverse l'application jusqu'à la base, et comment ajouter une fonctionnalité sans casser les règles.

- Retour au [README](../../README.md)
- Règles de gestion : [REGLES-GESTION.md](../regles-gestion/REGLES-GESTION.md)
- Tests : [TESTS.md](../tests/TESTS.md)

---

## 1. Vue d'ensemble

Application **de bureau Java 21** (JavaFX, vues écrites en Java, sans FXML ni CSS) qui travaille **directement sur la base MySQL `devdb`**, la même que l'espace Pro PHP. L'accès aux données se fait en **JDBC pur** (pas d'ORM, pas de Spring).

| Élément | Choix | Pourquoi |
|---|---|---|
| Langage | Java 21 | CT-01 |
| Interface | JavaFX 21 (`javafx-controls`), vues écrites en Java | Application de bureau ; deux IHM interchangeables (§8) |
| Thème de l'IHM moderne | AtlantaFX 2.0.1 (PrimerLight) + `css/easy2drive.css`, police Inter, icônes Ikonli (Feather) | Direction artistique des maquettes ; toutes les couleurs dans une seule feuille CSS |
| Base | MySQL `devdb`, partagée avec l'espace Pro | EX-01, EX-02, CT-02 |
| Accès aux données | JDBC + `PreparedStatement` | Simple, aucune injection SQL possible |
| Mots de passe | bcrypt (`org.mindrot:jbcrypt`), compatible `password_hash` PHP | Les deux applications partagent les mêmes comptes (EX-03, CT-05) |
| Build | Maven via le wrapper `mvnw` | Aucun outil à installer à part un JDK (CT-06) |
| Tests | JUnit 5 + H2 en mémoire (mode MySQL) | Tester services et SQL sans toucher à `devdb` |

---

## 2. Les couches

```
 ┌──────────────┐   clic    ┌──────────────┐  appelle  ┌──────────────┐   SQL    ┌────────────┐
 │    view/     │ ────────▶ │   service/   │ ────────▶ │    dao/      │ ───────▶ │   MySQL    │
 │ écrans JavaFX│ ◀──────── │ règles métier│ ◀──────── │ requêtes SQL │ ◀─────── │  devdb    │
 └──────────────┘  objets   └──────────────┘  objets   └──────────────┘  lignes  └────────────┘
        │          ou erreur        │                          │
        └──────────────┬────────────┴──────────────────────────┘
                       ▼
                  ┌──────────┐      ┌───────────┐      ┌───────────┐
                  │  model/  │      │ session/  │      │  config/  │
                  │  POJO    │      │ qui est   │      │ connexion │
                  └──────────┘      │ connecté  │      │ par rôle  │
                                    └───────────┘      └───────────┘
```

**Règle d'or : chaque couche ne parle qu'à celle juste en dessous.**
- Une vue n'écrit **jamais** de SQL et n'appelle **jamais** un DAO.
- Un DAO ne connaît **pas** l'utilisateur connecté et ne décide rien : il reçoit l'id de l'auto-école en paramètre.
- C'est le service qui vérifie les droits, valide les saisies, ouvre la connexion et gère les transactions.

---

## 3. Les dossiers

Tout le code est dans `src/main/java/fr/easy2drive/gestion/`.

### `model/` : les données

Classes simples (attributs + getters/setters), une par table. Elles transportent les données entre les couches.

| Classe | Table | Remarque |
|---|---|---|
| `Utilisateur` | `Utilisateur` (+ raison sociale de `AutoEcole`) | Classe mère |
| `Eleve` | `Eleve` | Hérite de `Utilisateur` ; champs de suivi pour le tableau de bord (inscription, référent, dernière leçon, nombre de leçons) |
| `Formateur` | `Formateur` | Hérite de `Utilisateur` |
| `Lecon` | `Lecon` | Contient aussi l'identité de l'élève et du formateur, lue par jointure pour l'affichage |
| `Identifiants` | Résultat de la requête de connexion | `record` Java |
| `TableauDeBord` | : (calculé) | `record` : leçons du jour, prochaines leçons, élèves sans référent, élèves sans leçon récente, anomalies |
| `Anomalie` | : (calculée) | `record` : type, date, description |

### `dao/` : le SQL

**Le seul endroit du projet où l'on écrit du SQL.** Une classe par table. Chaque méthode :
- reçoit une `Connection` déjà ouverte (elle ne l'ouvre ni ne la ferme) ;
- utilise **uniquement** des `PreparedStatement` avec des `?` ;
- filtre sur l'auto-école reçue en paramètre (RG-05) ;
- convertit le `ResultSet` en objets `model`, ou renvoie le nombre de lignes modifiées (0 = rien trouvé dans cette auto-école).

| Classe | Rôle |
|---|---|
| `UtilisateurDao` | Requête de connexion (reprise de `getCredentials` du PHP), chargement, ajout, modification, suppression |
| `EleveDao` | Liste des élèves actifs (avec formateur référent), liste de suivi (tableau de bord), ajout de la fiche élève, détachement du formateur référent ; archivage, réactivation, liste des archivés |
| `FormateurDao` | Liste des formateurs, ajout de la fiche formateur |
| `MotDePasseDao` | Ajout, changement, date de renouvellement |
| `LeconDao` | Recherche par critères facultatifs (période, élève, formateur), leçons d'un jour pour un élève/formateur (chevauchements), ajout, modification, suppression |

### `service/` : les règles métier

Le cerveau de l'application. Une méthode de service fait toujours, dans cet ordre :
1. **contrôle du rôle** (`exigerDirecteur()`, `Session.exigerConnexion()`) ;
2. **validation des saisies** (`Validation`, règles propres au service) ;
3. **ouverture de la connexion** avec le compte du rôle (`Database.getConnection()`) ;
4. **appel des DAO**, dans une transaction si plusieurs requêtes (`Transactions.executer`) ;
5. **traduction des erreurs SQL** en `ServiceException` avec un message lisible.

| Classe | Fonctionnalités |
|---|---|
| `AuthService` | Connexion, déconnexion, expiration du mot de passe (90 jours), renouvellement |
| `GestionService` | Élèves et formateurs : listes, ajout, modification, suppression ; archivage et réactivation des élèves (Directeur) |
| `ProfilService` | Modifier ses propres informations (tous les rôles) |
| `LeconService` | Leçons : recherche (planning jour/semaine/élève/formateur, critères), ajout, modification (déplacement), suppression (annulation), contrôle des chevauchements, formateurs disponibles sur un créneau |
| `TableauDeBordService` | Synthèse de l'activité : leçons du jour, prochaines leçons, élèves sans référent, élèves sans leçon depuis 30 jours, anomalies |
| `Validation` | Contrôles communs : champ obligatoire, email, traduction des erreurs SQL |
| `Transactions` | Exécute un bloc dans une transaction : `commit` si tout va bien, `rollback` sinon |
| `ServiceException` | Erreur métier dont le message est affiché tel quel à l'utilisateur |

Les règles « pures » (calculs sans base) sont des méthodes `static` à visibilité paquet, par exemple `AuthService.estExpire(...)` ou `LeconService.chevauchent(...)`, pour pouvoir les tester directement.

### `view/` : les écrans

Une classe JavaFX par écran. Une vue construit ses composants (`VBox`, `GridPane`, `TableView`…), appelle un service sur un clic et affiche le résultat ou l'erreur (`Alertes.erreur(e.getMessage())`).

Les écrans existent en **deux IHM** qui appellent les mêmes services (voir §8) :

| Dossier | Contenu |
|---|---|
| `view/` | `Ihm` (contrat d'une IHM) et `Formats` (dates, heures, durées en français, communs aux deux IHM) |
| `view/classique/` | IHM d'origine, style JavaFX par défaut |
| `view/moderne/` | IHM des maquettes, thème AtlantaFX et `css/easy2drive.css` |

**IHM classique**

| Classe | Écran | Accès |
|---|---|---|
| `IhmClassique` | Point d'entrée de l'IHM (thème Modena, écrans de départ) | : |
| `LoginView` | Connexion | Tous |
| `MainView` | Cadre : barre de navigation, « Bonjour, … », zone centrale | Connecté |
| `AccueilView` | Accueil selon le rôle | Connecté |
| `ProfilView` / `UpdateProfilView` | Mon profil / modifier mes informations | Connecté |
| `RenouvellementView` | Changer son mot de passe (forcé s'il a expiré) | Connecté |
| `GestionOngletsView` | Page Gestion : onglets Tableau de bord, Planning, Recherche, Leçons, Élèves et formateurs | Directeur |
| `TableauDeBordView` | Tableau de bord en tableaux | Directeur |
| `PlanningView` | Leçons d'une journée, ou prochaines leçons d'un élève / d'un formateur | Directeur |
| `RechercheView` | Recherche de leçons par critères | Directeur |
| `LeconView` | Leçons : liste, ajout, modification, suppression, formateurs disponibles | Directeur |
| `GestionView` / `UtilisateurFormView` | Élèves et formateurs : liste, ajout, suppression / modification | Directeur |

**IHM moderne**

| Classe | Écran | Accès |
|---|---|---|
| `IhmModerne` | Point d'entrée de l'IHM (thème AtlantaFX, feuille CSS, polices Inter) | : |
| `ConnexionModerne` | Connexion | Tous |
| `CadreModerne` | Menu latéral (Accueil, Gestion, Mon profil, bascule d'IHM, Déconnexion) et zone de contenu | Connecté |
| `AccueilModerne` | Accueil selon le rôle | Connecté |
| `ProfilModerne` | Mes informations et mot de passe (seul écran accessible si le mot de passe a expiré) | Connecté |
| `GestionModerne` | Page Gestion : onglets Tableau de bord, Planning, Recherche, Élèves, Formateurs ; navigation entre onglets (ouvrir une leçon, voir le planning d'un élève) | Directeur |
| `TableauDeBordModerne` | Indicateurs et listes du tableau de bord | Directeur |
| `PlanningModerne` | Vues Semaine et Jour, filtres Élève / Formateur, fiche de la leçon | Directeur |
| `GrilleHoraire` | Grille 7h–20h des vues Semaine et Jour (leçons simultanées côte à côte, ligne de l'heure actuelle) | : |
| `MiniCalendrier` | Calendrier du mois de la vue Jour | : |
| `FormulaireLecon` | Fenêtre « Ajouter / modifier une leçon » (formateurs disponibles uniquement) | Directeur |
| `RechercheModerne` | Recherche de leçons par critères | Directeur |
| `UtilisateursModerne` | Élèves ou formateurs : recherche, inscription, modification, suppression, accès au planning | Directeur |
| `Ui`, `Logo` | Fabriques de composants ; logo construit à partir du SVG | : |

Dans chaque IHM, le cadre (`MainView` ou `CadreModerne`) est le chef d'orchestre : chaque bouton de navigation remplace le contenu central. Tant que le mot de passe est expiré, la navigation est bloquée. À la connexion, le Directeur arrive sur le tableau de bord (exigence 4).

### `config/` : la connexion

`Database` lit `src/main/resources/db.properties` (jamais écrit en dur, CT-04) et ouvre la connexion avec **le compte MySQL du rôle connecté** (voir §5).

### `session/` : qui est connecté

`Session` garde en mémoire l'utilisateur connecté : id, identité, rôle et surtout **`idAutoEcole`**, utilisé par toutes les requêtes (RG-05). Équivalent de `$_SESSION` en PHP.

### `util/` : outils transverses

| Classe | Rôle |
|---|---|
| `PasswordUtil` | Hachage et vérification bcrypt compatibles PHP (`$2y$` ↔ `$2a$`), règle de complexité, jauge de force |
| `Alertes` | Boîtes de dialogue d'information, d'erreur et de confirmation (avec la feuille de style de l'IHM courante) |

### Racine du package

| Classe | Rôle |
|---|---|
| `App` | Point d'entrée JavaFX : ouvre la connexion, puis la fenêtre principale, avec l'IHM choisie ; bascule d'IHM (§8) |
| `Launcher` | Lance `App` depuis un IDE sans l'erreur « JavaFX runtime components are missing » |

### Hors du code Java

| Chemin | Contenu |
|---|---|
| `src/main/resources/db.properties` | URL de la base et identifiants des 4 comptes : **ignoré par git** |
| `src/main/resources/db.properties.example` | Modèle à copier |
| `src/main/resources/css/easy2drive.css` | Couleurs (variables) et styles de l'IHM moderne |
| `src/main/resources/fonts/` | Police Inter (Regular, Medium, SemiBold, Bold) et sa licence OFL |
| `src/main/resources/images/easy2drive-logo.svg` | Logo, lu par `Logo` |
| `src/test/` | Tests JUnit, base H2 de test : voir [TESTS.md](../tests/TESTS.md) |
| `docs/` | Documentation : voir le [README](../../README.md#documentation) |
| `pom.xml` | Dépendances et plugins Maven |

---

## 4. Parcours d'une action : « ajouter une leçon »

Dans l'IHM moderne, c'est `FormulaireLecon` qui joue ce rôle (et `formateursDisponibles` remplit la liste des formateurs) ; la suite est identique, puisque le service est le même.

1. **`LeconView`** (IHM classique) : le clic sur « Ajouter la leçon » construit un objet `Lecon` à partir du formulaire. L'heure et la durée saisies sont lues par `LeconService.lireHeure/lireDuree` (message clair si le format est faux). Puis appel de `service.ajouter(lecon)`.
2. **`LeconService.ajouter`**
   - `exigerDirecteur()` ;
   - `valider(lecon)` : champs obligatoires, durée > 0, fin avant minuit ;
   - `Transactions.executer(...)` ouvre une connexion `cpt_dir` et démarre une transaction :
     - l'élève et le formateur appartiennent-ils à l'auto-école de la session ? (`UtilisateurDao.trouverParId`) ;
     - `LeconDao.listerDuJour(...)` récupère les leçons du jour de cet élève ou de ce formateur ;
     - `premierConflit(...)` cherche un chevauchement (RG-01, RG-02) → refus avec le motif ;
     - `LeconDao.inserer(...)` ;
   - `commit`, ou `rollback` en cas d'erreur.
3. **Retour à la vue** : succès : message « Leçon ajoutée » et rechargement du tableau. Échec : la `ServiceException` est affichée dans une boîte d'erreur.

---

## 5. Sécurité

### Comptes MySQL selon le rôle (CT-03)

L'application **n'utilise jamais de compte administrateur**. Comme le PHP (`modele/Database.php`), elle change de compte MySQL selon le rôle :

| Situation | Compte | Méthode |
|---|---|---|
| Avant connexion, et tout accès à `MotDePasse` | `cpt_auth` | `Database.getConnexionAuthentification()` |
| Directeur connecté | `cpt_dir` | `Database.getConnection()` |
| Formateur connecté | `cpt_for` | `Database.getConnection()` |
| Élève connecté | `cpt_ele` | `Database.getConnection()` |

Conséquence : l'inscription d'un élève ou d'un formateur utilise **deux comptes** (`cpt_dir` pour `Utilisateur` + `Eleve`/`Formateur`, `cpt_auth` pour `MotDePasse`). Si la seconde étape échoue, l'utilisateur créé est supprimé : il ne reste jamais de compte sans mot de passe. Détail dans [MIGRATION.md](../migration/MIGRATION.md), §4.3.

### Autres protections

| Protection | Où |
|---|---|
| Cloisonnement par auto-école (RG-05) | Chaque requête des DAO filtre sur l'auto-école ; l'id vient de `Session`, jamais d'un champ saisi |
| Injection SQL | `PreparedStatement` partout |
| Mots de passe | bcrypt coût 10, complexité (12 caractères, minuscule, majuscule, chiffre, spécial), expiration à 90 jours, renouvellement forcé |
| Écrans réservés | Contrôle du rôle dans le service **et** bouton masqué dans `MainView` |
| Configuration | Identifiants dans `db.properties`, ignoré par git (CT-04) |

---

## 6. Base de données

### Schéma utilisé par l'application

```
AutoEcole   (aId PK, aRaisonSociale, aRue, aCodePostal, aVille)
Utilisateur (uId PK, uLogin UNIQUE, uNom, uPrenom, uEmail UNIQUE, uIdAutoEcole → AutoEcole, uDirecteur)
Eleve       (eIdUtilisateur PK → Utilisateur, eDateNaissance, eRue, eCodePostal, eVille,
             eDateInscription, eNEPH UNIQUE, eIdFormateur → Formateur,
             eArchivage [v2], eEtat A_ATTRIBUER | EN_COURS | TERMINE [v4])
Archivage   (arId PK, arIdEleve → Eleve, arIdFormateur → Formateur, arAction ARCHIVAGE | REACTIVATION,
             arDate) [v4] : journal écrit par le trigger trg_eleve_archivage
Formateur   (fIdUtilisateur PK → Utilisateur, fNumeroAutorisation UNIQUE)
MotDePasse  (mIdUtilisateur → Utilisateur, mMdp, mDateRenouvellement)
Lecon       (lId PK, lIdEleve → Eleve, lIdFormateur → Formateur, lDate, lHeureDebut, lDuree en minutes) [v2]
```

Toutes les clés étrangères sont en `ON DELETE CASCADE`, sauf `Archivage.arIdFormateur` (`ON DELETE SET NULL` : supprimer un formateur garde le journal). Conséquences prises en compte dans le code :
- supprimer un formateur effacerait la fiche de ses élèves (`Eleve.eIdFormateur`) : ils sont **détachés** avant la suppression ;
- supprimer un élève ou un formateur supprime ses leçons : la confirmation le signale.

`Lecon` n'a pas de colonne auto-école : l'auto-école d'une leçon est **celle de son formateur**.

Schémas graphiques : [DOC-SLAM/Diagrammes/](../DOC-SLAM/Diagrammes/) (MCD v0 et v1, navigation, cas d'utilisation).

### Scripts SQL et ordre d'installation (CT-02)

Tous les scripts sont dans [docs/DOC-SLAM/SQL/devdb/](../DOC-SLAM/SQL/devdb/). Pour passer d'une base vide à la version utilisée par l'application :

| Étape | Script | Effet |
|---|---|---|
| 1 | `v0/export_v0.sql` | Tables v0, clés étrangères, jeu d'essai de l'espace Pro |
| 2 | `v2/update_devdb_v2.sql` | Ajoute `Eleve.eArchivage` et la table `Lecon` |
| 3 | `v2/privilèges_v2.sql` | Comptes et droits sur `devdb`, **y compris `Lecon`** (à exécuter en administrateur) |
| 4 | `v4/archivage_v4.sql` | `Eleve.eEtat`, table `Archivage` (journal), trigger `trg_eleve_archivage`, `SELECT` sur `Archivage` pour `cpt_dir` (à exécuter en administrateur ; voir [ARCHIVAGE.md](../archivage/ARCHIVAGE.md)) |
| 5 *(facultatif)* | `v4/jeu_données_dashboard_v4.sql` | Jeu d'essai du tableau de bord pour l'Auto-école du Centre, à partir du jeudi 19/11/2026 ; résultats attendus dans [TESTS.md §7](../tests/TESTS.md#7-jeu-dessai-du-tableau-de-bord) |
| *(ancien)* | `v2/jeu_données_leçon_v2.sql` | Leçons d'essai, qui utilisent les élèves (uId 18 à 27) et formateurs (uId 6 à 15) du jeu d'essai |

Variante : `v2/tables_devdb_v2.sql` + `v2/jeu_données_v2.sql` créent directement une base v2 complète avec son jeu d'essai, à la place des étapes 1 et 2.

> **Attention** : les scripts `v3/` (`devdb_v3.sql`, `privileges_v3.sql`, `trigger_archivage.sql`) contiennent la première version de l'archivage. Son trigger `trg_eleve_etat` est remplacé par celui de `v4/archivage_v4.sql` : si la v3 a été appliquée, exécuter la v4 après.
>
> **Attention** : les anciens scripts `v0/privilege.sql` et `v1/privilèges_v1.sql` ne donnent aucun droit sur `Lecon` : avec eux, l'écran Leçons échoue avec « command denied ». Utiliser `v2/privilèges_v2.sql`. Vérification : `SHOW GRANTS FOR 'cpt_dir'@'%';`

---

## 7. Ajouter une fonctionnalité : la marche à suivre

Exemple : afficher les élèves suivis par un formateur.

1. **Base** : si le schéma change, écrire un script SQL versionné dans `docs/DOC-SLAM/SQL/devdb/vX/` (EX-02, CT-02) et mettre à jour `src/test/resources/schema-test.sql`.
2. **`model/`** : ajouter les attributs nécessaires.
3. **`dao/`** : la requête, avec `PreparedStatement` et le filtre sur l'auto-école.
4. **`service/`** : contrôle du rôle, validation, connexion, transaction si besoin. Mettre les calculs dans des méthodes `static` testables.
5. **`view/`** : l'écran, qui n'appelle que le service, **dans les deux IHM** : une version simple dans `view/classique/`, une version aux couleurs de la maquette dans `view/moderne/` (styles dans `css/easy2drive.css`, aucune couleur dans le Java) ; l'entrée de menu ou l'onglet dans chaque IHM.
6. **Droits MySQL** : si un compte a besoin d'un nouveau droit, l'ajouter au script de privilèges.
7. **Tests** : une classe `XxxServiceTest` qui étend `BaseDeTest` (voir [TESTS.md](../tests/TESTS.md)), dont au moins un test de cloisonnement entre auto-écoles.
8. **Documentation** : la règle dans [REGLES-GESTION.md](../regles-gestion/REGLES-GESTION.md), l'avancement dans le [README](../../README.md).
9. `mvnw test` doit passer, puis commit.

---

## 8. Deux IHM : classique et moderne

> Résumé. La description complète (chaque écran avec capture, classes CSS, fonctionnement de la grille, journal des modifications) est dans [docs/ihm/IHM.md](../ihm/IHM.md).

L'application a **deux interfaces homme-machine complètes**, et l'utilisateur passe de l'une à l'autre en un clic, sans se déconnecter. C'est possible parce que l'architecture sépare l'affichage du reste : les vues ne font qu'appeler les services, et toute la logique (droits, règles, SQL, session) se trouve en dessous. On remplace donc uniquement la couche `view/`.

```
         IHM classique                     IHM moderne
         view/classique/                   view/moderne/
         IhmClassique                      IhmModerne
                    \                     /
                     ▼                   ▼
          service/  (règles, droits, transactions)   ← commun
          dao/      (SQL)                            ← commun
          model/, session/, config/                  ← commun
```

### Le contrat `Ihm`

`view/Ihm.java` décrit ce que doit fournir une IHM :

| Méthode | Rôle |
|---|---|
| `code()` | Identifiant mémorisé dans les préférences (`classique` / `moderne`) |
| `libelleBascule()` | Texte du bouton qui mène à l'autre IHM |
| `largeur()`, `hauteur()` | Taille de fenêtre conseillée |
| `appliquerTheme(Scene)` | Thème de l'IHM : Modena seul (classique) ; AtlantaFX + `easy2drive.css` + polices Inter (moderne) |
| `ecranConnexion(App)`, `ecranPrincipal(App)` | Premiers écrans |

### La bascule

- `App` garde l'IHM courante. `App.basculerIhm()` choisit l'autre IHM, applique son thème et réaffiche l'écran en cours : connexion si personne n'est connecté, sinon écran principal. **La session est conservée** : elle ne dépend pas de l'affichage.
- Le choix est mémorisé sur le poste (`java.util.prefs.Preferences`, clé `ihm`). Au premier lancement, l'IHM moderne est utilisée.
- Le bouton de bascule est présent dans les deux IHM : écran de connexion, barre du haut (classique), menu latéral (moderne).

### Ce qui est commun et ce qui change

| | IHM classique | IHM moderne |
|---|---|---|
| Fonctions | Toutes (tableau de bord, planning, recherche, leçons, élèves, formateurs, profil) | Toutes |
| Planning | Tableaux : leçons d'une journée, prochaines leçons d'un élève / d'un formateur | Grille Semaine et Jour, mini-calendrier, fiche de leçon |
| Saisie d'une leçon | Formulaire dans l'onglet Leçons ; bouton « Formateurs disponibles » | Fenêtre de saisie qui ne propose que les formateurs disponibles |
| Style | JavaFX par défaut, aucune feuille CSS | AtlantaFX + `css/easy2drive.css`, police Inter, icônes Feather |
| Règles, contrôles, messages d'erreur | Identiques : ils viennent des services | Identiques |

### Direction artistique de l'IHM moderne

Toutes les couleurs sont des variables de `css/easy2drive.css` (aucune dans le code Java) :

| Variable | Valeur | Usage |
|---|---|---|
| `-e2d-principale` | `#9293e7` | Boutons principaux, leçon sélectionnée, jour actuel |
| `-e2d-fond` | `#f0f2fd` | Fond des pages |
| `-e2d-texte` / `-e2d-texte-secondaire` | `#1c1d4a` / `#5f6180` | Textes |
| `-e2d-accent` | `#3d3ea3` | Élément actif, ligne de l'heure actuelle |
| `-e2d-clair` / `-e2d-bordure` | `#dcdcf8` / `#e2e4f6` | Variante claire, bordures |
| `-e2d-danger` | `#a3263a` | Suppression, erreurs, alertes |
| `-e2d-logo-chiffre` | `#5b5cc4` | Le « 2 » du logo |
| `-e2d-formateur-0` à `-5` | palette | Une couleur par formateur dans le planning (attribuée selon leur rang dans l'auto-école) |

Les variables d'AtlantaFX (`-color-accent-emphasis`, `-color-fg-default`…) sont redirigées vers cette palette, pour que les composants standard (champs, tableaux, listes) suivent la même charte. Police Inter embarquée (licence OFL), coins arrondis de 10 à 20 px, zones cliquables d'au moins 44 px.

### Ajouter un écran

Créer la vue dans les deux dossiers, l'ajouter à la navigation de chaque IHM (`MainView`/`GestionOngletsView` et `CadreModerne`/`GestionModerne`), et mettre les nouveaux styles dans `easy2drive.css` uniquement.
