# Easy2Drive Gestion

Application de bureau Java (JavaFX + JDBC) pour le secrétariat des auto-écoles Easy2Drive : tableau de bord d'activité, planning des leçons, recherche, gestion des élèves et des formateurs. Elle travaille sur **la même base MySQL `devdb`** que l'espace Pro PHP.

Elle propose **deux interfaces au choix**, qui partagent exactement les mêmes services et la même base : une **interface moderne** (menu latéral, planning en grille, thème AtlantaFX) et l'**interface classique** d'origine. Un bouton permet de passer de l'une à l'autre sans se déconnecter ([ARCHITECTURE.md §8](docs/architecture/ARCHITECTURE.md#8-deux-ihm--classique-et-moderne)).

Projet réalisé dans le cadre de la **mission 3** : [cahier des charges E2D-M3-CDC](docs/CAHIER-DES-CHARGES.md).

## Sommaire

1. [Avancement par rapport au cahier des charges](#avancement-par-rapport-au-cahier-des-charges)
2. [Démarrage rapide (mode opératoire)](#démarrage-rapide-mode-opératoire)
3. [Lancement au lycée (Debian 13, derrière le proxy)](#lancement-au-lycée-debian-13-derrière-le-proxy)
4. [Tests](#tests)
5. [Documentation](#documentation)
6. [Structure du dépôt](#structure-du-dépôt)

---

## Avancement par rapport au cahier des charges

**État** : « Fait » (fait et testé), « Partiel » ou « À faire ». Priorité du cahier des charges : **exigences 3 et 4**.

### Exigences fonctionnelles

| Exigence | Fonctionnalité | État |
|---|---|---|
Toutes les fonctions sont regroupées dans la page **Gestion** (Directeur), en onglets, dans les deux interfaces.

| Exigence | Fonctionnalité | État |
|---|---|---|
| **3. Planning des leçons** | Créer, modifier (déplacer), annuler une leçon | Fait |
| | Refus des chevauchements élève et formateur, avec le motif (RG-01, RG-02) | Fait |
| | Repérer les formateurs disponibles sur un créneau (RG-03) | Fait : la fenêtre de saisie ne propose que les formateurs libres |
| | Consulter les leçons d'une journée | Fait : vue Jour (moderne), tableau par jour (classique) |
| | Consulter le planning d'un élève / d'un formateur | Fait : filtres du planning, bouton « Voir le planning » des listes |
| | Retrouver une leçon à partir de critères | Fait : onglet Recherche (élève, formateur, période) |
| **4. Tableau de bord** | Leçons du jour, prochaines leçons, élèves sans référent, élèves sans leçon depuis 30 jours, anomalies | Fait : onglet affiché à la connexion du Directeur |
| **1. Élèves** | Inscrire un élève | Fait |
| | Rechercher un élève | Fait : recherche par nom, prénom ou email (interface moderne) |
| | Modifier ses coordonnées | Partiel : nom, prénom, email (pas l'adresse) |
| | Consulter son formateur référent | Fait (IHM classique) : colonnes du formateur dans la liste des élèves |
| | Ouvrir sa fiche, état de formation | En cours (autre membre de l'équipe) |
| | Archiver un dossier (RG-04), le réactiver pour un retour | Fait : boutons Archiver / Réactiver et vue des élèves archivés dans les deux IHM ([ARCHIVAGE.md](docs/archivage/ARCHIVAGE.md)) |
| **2. Formateurs** | Liste et coordonnées | Fait |
| | Élèves suivis par un formateur | Fait (IHM classique) : colonnes « Nb Élèves » et « Élèves assignés » de la liste des formateurs |

### Règles et contraintes

| | État | Détail |
|---|---|---|
| RG-01, RG-02 Chevauchements | Fait | [REGLES-GESTION.md](docs/regles-gestion/REGLES-GESTION.md) |
| RG-03 Disponibilité | Fait | Formateurs disponibles proposés dans la saisie d'une leçon |
| RG-04 Archivage | Fait | Dossier conservé en place, journal `Archivage` alimenté par un trigger, réactivation possible |
| RG-05 Établissement | Fait | Testé sur toutes les fonctionnalités |
| RG-06 Traçabilité RGPD | À faire | Base `bdRgpdLog` existante mais jamais alimentée (ni en PHP, ni en Java) |
| CT-01 Java · CT-04 Configuration hors du code | Fait | |
| CT-02 Scripts SQL versionnés | Fait | [docs/DOC-SLAM/SQL/](docs/DOC-SLAM/SQL/) |
| CT-03 Pas de compte administrateur | Fait | Un compte MySQL par rôle |
| CT-05 Sécurité | Partiel | bcrypt, complexité, expiration ; journalisation à faire (RG-06) |
| CT-06 Déploiement | Fait | Ce README |

La fiche élève et le suivi de l'état de formation sont réalisés par un autre membre de l'équipe ; le compte Secrétaire sera ajouté plus tard. Les décisions prises et celles qui restent à prendre (journalisation) sont listées dans [REGLES-GESTION.md §3](docs/regles-gestion/REGLES-GESTION.md#3-points-à-trancher).

---

## Démarrage rapide (mode opératoire)

### 1. Prérequis

- Un **JDK 21** ou plus récent, avec `JAVA_HOME` renseigné.
- Un serveur **MySQL** (ou MariaDB) accessible.
- Maven n'est pas nécessaire : le wrapper `mvnw` le télécharge au premier lancement.

### 2. Base de données

Exécuter les scripts de [docs/DOC-SLAM/SQL/devdb/](docs/DOC-SLAM/SQL/devdb/) dans l'ordre indiqué dans [ARCHITECTURE.md §6](docs/architecture/ARCHITECTURE.md#6-base-de-données) :

1. `v0/export_v0.sql` : tables et jeu d'essai de l'espace Pro ;
2. `v2/update_devdb_v2.sql` : table `Lecon` et colonne `Eleve.eArchivage` ;
3. `v2/privilèges_v2.sql` : comptes MySQL et droits (en administrateur) ;
4. `v4/archivage_v4.sql` : archivage : état de formation, journal `Archivage`, trigger (en administrateur) ;
5. *(facultatif)* `v4/jeu_données_dashboard_v4.sql` : jeu d'essai qui montre tout le tableau de bord, à partir du jeudi 19/11/2026 ([TESTS.md §7](docs/tests/TESTS.md#7-jeu-dessai-du-tableau-de-bord)).

Si la base de l'espace Pro existe déjà, seules les étapes 2, 3 et 4 sont nécessaires.

### 3. Configuration

Copier `src/main/resources/db.properties.example` en `src/main/resources/db.properties`, puis renseigner l'adresse de la base `devdb` et les mots de passe des quatre comptes MySQL (`cpt_auth`, `cpt_dir`, `cpt_for`, `cpt_ele`). Ce fichier est ignoré par git.

L'application change de compte MySQL selon le rôle de l'utilisateur connecté et n'utilise jamais de compte administrateur ([ARCHITECTURE.md §5](docs/architecture/ARCHITECTURE.md#5-sécurité)).

### 4. Lancement

```
mvnw javafx:run             (Windows)
bash ./mvnw javafx:run      (Git Bash, Linux, macOS)
```

Depuis un IDE : lancer la classe `fr.easy2drive.gestion.Launcher`.

### 5. Prise en main

- **Comptes du jeu d'essai** : login au format `Prenom.InitialeNom` (par exemple `Sophie.M`), mot de passe `Test1234!`. Les directeurs ont les uId 1 à 5.
- **Première connexion** : le mot de passe du jeu d'essai n'a jamais été renouvelé, l'application impose d'en choisir un nouveau (12 caractères minimum, avec minuscule, majuscule, chiffre et caractère spécial).
- **Choisir son interface** : bouton « Interface classique » / « Nouvelle interface » (menu de gauche, barre du haut ou écran de connexion). Le choix est mémorisé sur le poste ; l'application s'ouvre par défaut dans l'interface moderne.
- **Menu** : *Accueil*, *Gestion* (directeur), *Mon profil* (informations et mot de passe), *Déconnexion*.
- **Gestion** (directeur), ouverte automatiquement à la connexion, sur le tableau de bord :

| Onglet | Interface moderne | Interface classique |
|---|---|---|
| Tableau de bord | Indicateurs et listes ; double clic sur une leçon = l'ouvrir dans le planning ; « Actualiser » | Mêmes listes en tableaux |
| Planning | Vues **Semaine** (lundi–samedi, 7h–20h) et **Jour** (grille, mini-calendrier, fiche de la leçon avec Modifier / Supprimer) ; navigation ‹ Aujourd'hui › ; filtres Élève / Formateur ; clic sur un créneau libre ou « Ajouter une leçon » = fenêtre de saisie avec les seuls formateurs disponibles | Leçons d'une journée, ou prochaines leçons d'un élève / d'un formateur |
| Recherche | Élève, formateur, période ; double clic = ouvrir dans le planning | Mêmes critères, résultats en tableau |
| Leçons | (dans le planning) | Liste, ajout, modification, suppression ; bouton « Formateurs disponibles sur ce créneau » |
| Élèves, Formateurs | Recherche par nom, inscription, modification, suppression, « Voir le planning » | Onglet « Élèves et formateurs » |

---

## Lancement au lycée (Debian 13, derrière le proxy)

### 1. Configurer le proxy pour Maven (une seule fois)

Créer le fichier `~/.m2/settings.xml` :

```bash
mkdir -p ~/.m2
cat > ~/.m2/settings.xml <<'EOF'
<settings>
    <proxies>
        <proxy>
            <id>lycee-http</id>
            <active>true</active>
            <protocol>http</protocol>
            <host>10.121.38.1</host>
            <port>8080</port>
        </proxy>
        <proxy>
            <id>lycee-https</id>
            <active>true</active>
            <protocol>https</protocol>
            <host>10.121.38.1</host>
            <port>8080</port>
        </proxy>
    </proxies>
</settings>
EOF
```

### 2. Lancer l'application

```bash
bash ./mvnw javafx:run
```

Les PC du lycée n'ont pas le JDK complet de Debian : il manque `javac` et le fichier `ct.sym`, ce qui fait échouer l'option `--release 21` (`release version 21 not supported`). Le profil Maven `jre-sans-ct-sym` du `pom.xml` détecte cette absence et compile automatiquement avec `-source`/`-target`, il n'y a donc rien à ajouter à la commande.

Si l'erreur apparaît quand même (ancien `pom.xml`), forcer ce mode :

```bash
bash ./mvnw -Dmaven.compiler.release= -Dmaven.compiler.source=21 -Dmaven.compiler.target=21 javafx:run
```

Si `./mvnw` affiche `/bin/sh^M: bad interpreter`, convertir ses fins de ligne : `sed -i 's/\r$//' mvnw`.

---

## Tests

```
mvnw test
```

**151 tests JUnit** couvrent chaque fonctionnalité et chaque règle de gestion : connexion, mots de passe, gestion des élèves et formateurs, archivage et réactivation, profil, leçons et chevauchements, formateurs disponibles, recherche, tableau de bord, cloisonnement entre auto-écoles. Ils testent les services, communs aux deux interfaces. Ils n'ont besoin ni de MySQL ni de `db.properties` : ils utilisent une base H2 en mémoire, recréée avant chaque test. **À lancer avant chaque commit.**

Détail, jeu d'essai, correspondance avec la recette du cahier des charges et scénarios de recette manuelle : [docs/tests/TESTS.md](docs/tests/TESTS.md).

---

## Documentation

| Document | Pour qui, pour quoi |
|---|---|
| [docs/CAHIER-DES-CHARGES.md](docs/CAHIER-DES-CHARGES.md) | Le besoin : exigences, règles RG-xx, contraintes CT-xx, recette REC-xx |
| **Architecture** : [docs/architecture/ARCHITECTURE.md](docs/architecture/ARCHITECTURE.md) | Couches et dossiers, parcours d'une action, sécurité et comptes MySQL, schéma de la base et ordre des scripts, marche à suivre pour ajouter une fonctionnalité |
| **Archivage** : [docs/archivage/ARCHIVAGE.md](docs/archivage/ARCHIVAGE.md) | Archivage et réactivation des élèves : principe, table de journal et trigger, effets sur l'application, installation du script v4, tests, corrections apportées à la v3 |
| **IHM** : [docs/ihm/IHM.md](docs/ihm/IHM.md) | Les deux interfaces et la bascule, chaque écran (avec captures), direction artistique, fonctionnement du planning, faire évoluer l'interface, journal des modifications |
| **Règles de gestion** : [docs/regles-gestion/REGLES-GESTION.md](docs/regles-gestion/REGLES-GESTION.md) | Chaque règle : énoncé, code qui l'applique, tests qui la vérifient, état ; points à trancher |
| **Tests** : [docs/tests/TESTS.md](docs/tests/TESTS.md) | Stratégie, base de test H2, jeu d'essai, classes de test, recette REC-xx, scénarios manuels |
| **Migration** : [docs/migration/MIGRATION.md](docs/migration/MIGRATION.md) | Phase 1 : reprise de l'espace Pro PHP page par page, schéma v0, hachage, comptes MySQL, bugs du PHP corrigés |
| **Base de données** : [docs/DOC-SLAM/](docs/DOC-SLAM/) | Diagrammes (MCD, navigation, cas d'utilisation) et scripts SQL v0, v1, v2 |

### Prompts

| Fichier | Contenu |
|---|---|
| [docs/CLAUDE.md](docs/CLAUDE.md) | Consignes générales : objectif, stack imposée, architecture, règles impératives, méthode de travail |
| [src/main/java/fr/easy2drive/gestion/view/CLAUDE.md](src/main/java/fr/easy2drive/gestion/view/CLAUDE.md) | Mise en place de l'IHM et du visuel : deux IHM, direction artistique, écrans, méthode de travail étape par étape avec validation |
| [src/test/CLAUDE.md](src/test/CLAUDE.md) | Tests : base H2, jeu d'essai, ce qu'il faut couvrir, conventions |

---

## Structure du dépôt

```
Easy2Drive-Gestion/
├── README.md                        (ce fichier)
├── pom.xml                          dépendances (JavaFX, AtlantaFX, Ikonli, MySQL, jBCrypt, JUnit, H2)
├── mvnw, mvnw.cmd, .mvn/            wrapper Maven
├── src/
│   ├── main/
│   │   ├── java/fr/easy2drive/gestion/
│   │   │   ├── App.java, Launcher.java
│   │   │   ├── config/              connexion MySQL selon le rôle
│   │   │   ├── session/             utilisateur connecté
│   │   │   ├── model/               POJO (Utilisateur, Eleve, Formateur, Lecon, TableauDeBord, Anomalie)
│   │   │   ├── dao/                 requêtes SQL
│   │   │   ├── service/             règles métier (communes aux deux IHM)
│   │   │   ├── view/                Ihm, Formats, CLAUDE.md (prompt IHM)
│   │   │   │   ├── classique/       IHM classique (écrans d'origine)
│   │   │   │   └── moderne/         IHM moderne (maquettes, AtlantaFX)
│   │   │   └── util/                mots de passe, alertes
│   │   └── resources/
│   │       ├── db.properties        identifiants MySQL (ignoré), modèle : db.properties.example
│   │       ├── css/easy2drive.css   toutes les couleurs et styles de l'IHM moderne
│   │       ├── fonts/               police Inter (licence OFL)
│   │       └── images/              logo easy2drive (SVG)
│   └── test/
│       ├── CLAUDE.md                prompt des tests
│       ├── java/fr/easy2drive/gestion/   BaseDeTest + une classe de test par classe testée
│       └── resources/               db.properties H2, schema-test.sql
└── docs/
    ├── CAHIER-DES-CHARGES.md
    ├── CLAUDE.md
    ├── architecture/ARCHITECTURE.md
    ├── ihm/IHM.md, ihm/captures/    interfaces, captures d'écran
    ├── archivage/ARCHIVAGE.md       archivage des élèves
    ├── regles-gestion/REGLES-GESTION.md
    ├── tests/TESTS.md
    ├── migration/MIGRATION.md
    └── DOC-SLAM/                    diagrammes et scripts SQL
```
