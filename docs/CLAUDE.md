# CLAUDE.md — Easy2Drive Gestion (mission 3)

## Objectif

**Easy2Drive Gestion** est une **application de bureau Java** destinée au secrétariat des auto-écoles. Elle travaille sur **la même base MySQL `devdb`** que l'espace Pro PHP (dépôt `Easy2Drive---G1`).

- **Phase 1 (terminée)** : reprise à l'identique des pages de l'espace Pro, avec correction des bugs graves du PHP. Historique et décisions : `docs/migration/MIGRATION.md`.
- **Phase 2 (en cours)** : le **cahier des charges de la mission 3** (`docs/CAHIER-DES-CHARGES.md`) fixe le périmètre. **Priorité : exigences 3 (planning des leçons) et 4 (tableau de bord)**, puis 1 (élèves) et 2 (formateurs).

L'avancement exigence par exigence est tenu dans le `README.md`. Les règles de gestion et leur état sont dans `docs/regles-gestion/REGLES-GESTION.md`, avec une section « Points à trancher » : **ne développe pas un point listé là sans décision de l'utilisateur.**

**Ce qui compte, c'est que chaque écran fonctionne.** L'application a **deux IHM** qui appellent les mêmes services (voir « Interface et style ») : la classique, en composants JavaFX standard sans mise en forme, et la moderne, qui suit la direction artistique des maquettes.

## Documentation de référence

| Document | Contenu |
|---|---|
| `docs/CAHIER-DES-CHARGES.md` | **Périmètre**, exigences, règles RG-xx, contraintes CT-xx, recette REC-xx |
| `README.md` | Point d'entrée : installation, avancement, plan de la doc |
| `docs/architecture/ARCHITECTURE.md` | Couches, dossiers, sécurité, base de données et ordre des scripts SQL, marche à suivre pour une fonctionnalité |
| `docs/regles-gestion/REGLES-GESTION.md` | Chaque règle : énoncé, code, tests, état ; points à trancher |
| `docs/archivage/ARCHIVAGE.md` | Archivage et réactivation des élèves : principe, journal, trigger, script v4 |
| `docs/ihm/IHM.md` + `src/main/java/fr/easy2drive/gestion/view/CLAUDE.md` | Les deux IHM, chaque écran, direction artistique ; consignes et méthode de travail pour faire évoluer l'interface |
| `docs/tests/TESTS.md` + `src/test/CLAUDE.md` | Stratégie de test, jeu d'essai, recette ; consignes pour écrire les tests |
| `docs/migration/MIGRATION.md` | Phase 1 : pages PHP, schéma v0, hachage, comptes MySQL, bugs corrigés |
| `docs/DOC-SLAM/` | Schémas (MCD, navigation, cas d'utilisation) et scripts SQL v0, v1, v2 |

- Le schéma en vigueur est **v0 + `v2/update_devdb_v2.sql`** (table `Lecon`, colonne `Eleve.eArchivage`) **+ `v4/archivage_v4.sql`** (`Eleve.eEtat`, journal `Archivage`, trigger `trg_eleve_archivage`). Les droits viennent de `v2/privilèges_v2.sql` et du script v4. La base s'appelle `devdb` ; `db.properties` peut viser une base locale de test. Si les scripts `v3/` ont été appliqués, exécuter la v4 après (elle remplace leur trigger).
- Archivage : les données d'un élève archivé restent en place, `Archivage` est un journal écrit par le trigger. Tout changement du trigger se reporte dans `src/test/java/fr/easy2drive/gestion/TriggerArchivageH2.java` (voir `docs/archivage/ARCHIVAGE.md`).
- Le script `donnees/devdbdrive.sql` du dépôt PHP est **obsolète**.
- Ne recopie jamais les mots de passe des scripts de privilèges dans la documentation ou le code.

## Stack imposée

- **Java 21** et **Maven** (wrapper `mvnw` fourni)
- **JavaFX** (`org.openjfx:javafx-controls`) avec des vues écrites en Java, sans FXML
- IHM moderne : **AtlantaFX** (`atlantafx-base`, thème PrimerLight) comme base, **Ikonli** (pack Feather) pour les icônes, police **Inter** embarquée ; pas de CalendarFX (grille de planning faite maison)
- **JDBC pur** avec `mysql-connector-j`, sans ORM ni Spring
- Mots de passe : **bcrypt**, compatible avec `password_hash(PASSWORD_DEFAULT)` du PHP.
  - Utilise `org.mindrot:jbcrypt`. PHP produit des hashs `$2y$` : remplace ce préfixe par `$2a$` avant d'appeler `BCrypt.checkpw`.
  - Les nouveaux hashs sont écrits en `$2y$10$`.
- Tests : **JUnit 5** + **H2** en mémoire (mode MySQL), `scope test`.
- Lancement : `mvnw javafx:run`, via le plugin `javafx-maven-plugin`.

## Architecture

```
src/main/java/fr/easy2drive/gestion/
├── App.java                 // point d'entrée, ouvre LoginView
├── config/Database.java     // connexions depuis db.properties, compte MySQL selon le rôle
├── session/Session.java     // utilisateur connecté + idAutoEcole
├── model/                   // POJO : Utilisateur, Eleve, Formateur, Lecon, TableauDeBord, Anomalie
├── dao/                     // une classe DAO par table, PreparedStatement uniquement
├── service/                 // règles métier (auth, gestion, profil, leçons, transactions)
├── view/                    // Ihm (contrat), Formats
│   ├── classique/           // IHM classique : un écran = une classe JavaFX
│   └── moderne/             // IHM moderne : maquettes, AtlantaFX, css/easy2drive.css
└── util/                    // PasswordUtil, Alertes
```

- `src/main/resources/db.properties` est **ignoré par git**. Il contient l'URL de `devdb` et les 4 comptes. `db.properties.example` est fourni.
- Les vues n'écrivent jamais de SQL : elles passent par les services, et les services passent par les DAO.
- Détail et marche à suivre pour une nouvelle fonctionnalité : `docs/architecture/ARCHITECTURE.md` §7.

## Règles impératives

1. **Établissement (RG-05)** : toutes les requêtes de lecture et d'écriture filtrent sur l'`uIdAutoEcole` de l'utilisateur connecté, conservé dans `Session`. Pour une leçon, l'auto-école est celle de son formateur.
2. **Requêtes préparées partout.** Aucune concaténation de valeurs saisies dans du SQL.
3. **Comptes MySQL selon le rôle (CT-03)**, comme `modele/Database.php` : `cpt_auth` pour la connexion et pour tout accès à `MotDePasse` ; `cpt_dir`, `cpt_for` et `cpt_ele` selon le rôle. Jamais de compte administrateur.
4. **Transactions** pour toute opération qui touche plusieurs tables avec un même compte. Si une opération doit utiliser deux comptes, comme l'inscription (Utilisateur et Eleve ou Formateur avec `cpt_dir`, puis MotDePasse avec `cpt_auth`), annule ce qui a été fait si la seconde étape échoue.
5. **Suppression** : `DELETE FROM Utilisateur`, les `ON DELETE CASCADE` font le reste. Avant de supprimer un formateur, détache ses élèves (`eIdFormateur = NULL`), sinon la cascade efface leur fiche.
6. **Schéma de la base (EX-02, CT-02)** : il peut évoluer, mais **uniquement par un script SQL versionné** dans `docs/DOC-SLAM/SQL/devdb/vX/`, **après accord de l'utilisateur**. Mets à jour dans le même commit `src/test/resources/schema-test.sql`, les droits nécessaires et `docs/architecture/ARCHITECTURE.md` §6. Ne modifie jamais la base directement.
7. **Mots de passe** : règle de complexité (`verifUpdatePassword`), expiration à 90 jours et renouvellement forcé, comme en PHP.
8. **Leçons (RG-01, RG-02)** : toute création ou tout déplacement contrôle le créneau sur toute sa durée, pour l'élève et pour le formateur, dans la même transaction que l'écriture. Le refus indique le motif.

## Écrans

Chaque fonction existe dans les deux IHM. Liste détaillée des classes : `docs/architecture/ARCHITECTURE.md` §3.

| Origine | IHM classique (`view/classique/`) | IHM moderne (`view/moderne/`) |
|---|---|---|
| `login.php` | `LoginView` | `ConnexionModerne` |
| `header.php` / `introPage.php` | `MainView` : barre Accueil, Mon profil, Gestion (Directeur), Déconnexion, bascule | `CadreModerne` : menu latéral, mêmes entrées |
| `accueil.php` | `AccueilView` | `AccueilModerne` |
| `profil.php`, `updateProfil.php`, `renouvellement.php` | `ProfilView`, `UpdateProfilView`, `RenouvellementView` | `ProfilModerne` |
| Page Gestion (Directeur), en onglets | `GestionOngletsView` | `GestionModerne` |
| CDC exigence 4 : tableau de bord | `TableauDeBordView` | `TableauDeBordModerne` |
| CDC exigence 3 : planning | `PlanningView` (tableaux), `LeconView` (saisie) | `PlanningModerne`, `GrilleHoraire`, `MiniCalendrier`, `FormulaireLecon` |
| CDC exigence 3 : recherche | `RechercheView` | `RechercheModerne` |
| `gestion.php`, `updateUser.php`, `delete.php` | `GestionView`, `UtilisateurFormView` | `UtilisateursModerne` |
| `logout.php` | Bouton « Déconnexion » | Entrée « Déconnexion » |

Les rôles fonctionnent comme dans le PHP : Directeur, Formateur, Élève. Seul le Directeur accède à la Gestion ; il y arrive à la connexion, sur le tableau de bord.

## Interface et style

- **Deux IHM, mêmes services.** Une nouvelle fonction se développe dans les deux : version simple dans `view/classique/`, version maquette dans `view/moderne/`. Aucune logique métier dans les vues. Bascule : `App.basculerIhm()`, contrat : `view/Ihm.java`.
- **Direction artistique de l'IHM moderne** (maquettes) : menu latéral à gauche, cartes blanches arrondies sur fond clair, sélecteurs en pastilles, grille de planning avec jour actuel et ligne de l'heure actuelle.
- **Toutes les couleurs dans `src/main/resources/css/easy2drive.css`**, sous forme de variables ; **aucune couleur dans le Java** :
  - principale `#9293e7` (boutons, leçon sélectionnée, jour actuel) ; fond `#f0f2fd` ;
  - texte `#1c1d4a`, texte secondaire `#5f6180` ;
  - accent foncé `#3d3ea3` (élément actif, ligne de l'heure actuelle) ;
  - variante claire `#dcdcf8`, bordures `#e2e4f6` ; danger `#a3263a` ;
  - une couleur par formateur dans le planning (`.formateur-0` à `.formateur-5`).
- Police **Inter**, coins arrondis de 10 à 16 px (20 pour la carte de connexion), zones cliquables d'au moins **44 px**.
- Logo : `src/main/resources/images/easy2drive-logo.svg`, affiché par `view/moderne/Logo` (couleurs par classes CSS).
- Pour vérifier un écran sans base MySQL, on peut le capturer en image sur la base H2 de test (scène JavaFX + `snapshot`), avec un outil jetable à ne pas committer.

## Hors périmètre — ne pas faire

- Ce que le cahier des charges exclut : présentations aux examens, horaires de travail et absences des formateurs.
- Toute réécriture ou modification du code PHP.
- Tests d'interface automatisés. Les tests JUnit sur les services et utilitaires sont attendus.
- Le compte `admin_easydrive` de `privilèges_v2.sql` ne doit pas être utilisé par l'application (CT-03).

## Méthode de travail

0. **Validation étape par étape** :
   - avant de coder, explore le projet, pose les questions qui changent le résultat (avec des options et une recommandation), propose un plan en étapes numérotées et **attends la validation explicite** de l'utilisateur ;
   - à la fin de chaque étape, résume ce qui a changé, ce qui a été vérifié et ce qui ne l'a pas été, puis **attends la validation avant l'étape suivante**, sauf autorisation explicite d'enchaîner ;
   - tout point imprévu interrompt l'enchaînement et donne lieu à une question.

   Le détail pour l'interface est dans `src/main/java/fr/easy2drive/gestion/view/CLAUDE.md`.
1. Après chaque modification :
   - compile et teste avec `mvnw test` (tous les tests doivent passer ; ajoute les tests de la nouvelle fonctionnalité selon `src/test/CLAUDE.md`) ;
   - lance l'application avec `mvnw javafx:run` et teste les boutons à la main ; pour un écran, vérifie aussi le rendu par capture (voir « Interface et style ») ;
   - mets à jour la documentation concernée (README pour l'avancement, IHM, REGLES-GESTION, TESTS, ARCHITECTURE) ;
   - propose un commit avec un message explicite, par exemple `feat(planning): …` ou `fix(lecon): …`, et **ne commite qu'avec l'accord de l'utilisateur**.
2. Ne laisse **aucun bouton factice**. Un bouton présent doit fonctionner.
3. Nommage : Java en camelCase. Garde les noms de colonnes de la base tels quels (`eIdUtilisateur`, `uIdAutoEcole`…) dans les DAO.
4. Si un point est ambigu, ajoute-le aux « Points à trancher » de `docs/regles-gestion/REGLES-GESTION.md` et **demande avant de trancher**.

## Définition de « terminé »

- `mvnw javafx:run` lance l'application sans erreur et `mvnw test` passe.
- Chaque exigence du cahier des charges marquée faite dans le README a son écran fonctionnel et ses tests.
- Les critères de recette REC-01 à REC-06 sont vérifiés (`docs/tests/TESTS.md`).
- Un utilisateur ne voit et ne modifie jamais les données d'une autre auto-école.
