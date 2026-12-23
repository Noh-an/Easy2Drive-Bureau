# Archivage des élèves

Ce document décrit l'archivage et la réactivation des dossiers d'élèves : le principe retenu, la base de données (colonnes, table de journal, trigger), le code Java, les écrans, les tests, et les corrections apportées à la première version.

- Retour au [README](../../README.md) · [Architecture](../architecture/ARCHITECTURE.md) · [Règles de gestion](../regles-gestion/REGLES-GESTION.md) · [IHM](../ihm/IHM.md) · [Tests](../tests/TESTS.md)
- Script SQL : [docs/DOC-SLAM/SQL/devdb/v4/archivage_v4.sql](../DOC-SLAM/SQL/devdb/v4/archivage_v4.sql)

## Sommaire

1. [Besoin](#1-besoin)
2. [Principe retenu : marquer et journaliser, sans déplacer](#2-principe-retenu--marquer-et-journaliser-sans-déplacer)
3. [Base de données](#3-base-de-données)
4. [Cycle de vie d'un dossier](#4-cycle-de-vie-dun-dossier)
5. [Effets de l'archivage sur l'application](#5-effets-de-larchivage-sur-lapplication)
6. [Code Java](#6-code-java)
7. [Écrans](#7-écrans)
8. [Installation](#8-installation)
9. [Tests](#9-tests)
10. [Historique : de la v3 à la v4](#10-historique--de-la-v3-à-la-v4)
11. [Limites et points d'attention](#11-limites-et-points-dattention)

---

## 1. Besoin

Cahier des charges, exigence 1 : *« archiver son dossier exploitable pour un possible retour de l'élève »*.

Règle **RG-04** : *« L'archivage d'un élève conserve les informations nécessaires à l'historique de son dossier. »*

Avant l'archivage, la seule possibilité était la **suppression définitive**, qui efface l'élève, son mot de passe et toutes ses leçons.

---

## 2. Principe retenu : marquer et journaliser, sans déplacer

Archiver un élève **ne copie ni ne déplace aucune donnée**. Tout son dossier reste à sa place :

| Données | Où elles restent |
|---|---|
| Identité, login, email, auto-école | `Utilisateur` |
| Date de naissance, adresse, NEPH, date d'inscription, formateur référent | `Eleve` |
| Mot de passe | `MotDePasse` |
| Leçons passées et prévues | `Lecon` |

Deux choses changent :

1. l'élève est **marqué** : `Eleve.eArchivage = 1` et `Eleve.eEtat = 'TERMINE'` ;
2. un **trigger** de la base écrit une ligne dans la table **`Archivage`**, qui sert de **journal** : qui, quand, avec quel formateur référent, archivage ou réactivation.

**Pourquoi ce choix** :
- le dossier reste **complet et exploitable** : la réactivation consiste à lever la marque, sans recopier de données ;
- **aucune donnée n'est dupliquée** : pas de risque d'écart entre une copie et l'original (RGPD) ;
- l'**historique** des archivages et réactivations est conservé dans le journal.

Copier une photo du dossier dans une table d'archive, pour qu'il survive à une suppression, a été envisagé mais pas retenu.

---

## 3. Base de données

### 3.1 Colonnes de `Eleve`

| Colonne | Type | Rôle |
|---|---|---|
| `eArchivage` | `TINYINT` (0/1), défaut 0 | Marque d'archivage (v2). C'est elle qui déclenche le journal. |
| `eEtat` | `ENUM('A_ATTRIBUER','EN_COURS','TERMINE')`, défaut `A_ATTRIBUER` | État de formation (créé par la v3, ajouté par la v4 s'il manque) |

États de formation :

| Valeur | Signification |
|---|---|
| `A_ATTRIBUER` | Pas encore de formateur référent |
| `EN_COURS` | Formation en cours avec un formateur référent |
| `TERMINE` | Formation terminée : c'est l'état d'un élève archivé |

### 3.2 Table `Archivage` : le journal

```
Archivage (arId           INT AUTO_INCREMENT PK,
           arIdEleve      INT NOT NULL     → Eleve(eIdUtilisateur)    ON DELETE CASCADE,
           arIdFormateur  INT NULL         → Formateur(fIdUtilisateur) ON DELETE SET NULL,
           arAction       ENUM('ARCHIVAGE','REACTIVATION') NOT NULL DEFAULT 'ARCHIVAGE',
           arDate         DATETIME NOT NULL DEFAULT current_timestamp())
```

| Colonne | Contenu |
|---|---|
| `arIdEleve` | L'élève concerné |
| `arIdFormateur` | Son formateur référent **au moment de l'opération** (NULL s'il n'en avait pas, ou si ce formateur a été supprimé depuis) |
| `arAction` | `ARCHIVAGE` ou `REACTIVATION` |
| `arDate` | Date et heure de l'opération |

Une ligne par opération : un élève archivé, réactivé puis archivé de nouveau a trois lignes.

### 3.3 Le trigger `trg_eleve_archivage`

```sql
CREATE TRIGGER trg_eleve_archivage
AFTER UPDATE ON Eleve
FOR EACH ROW
BEGIN
    IF NEW.eArchivage = 1 AND NOT (OLD.eArchivage <=> 1) THEN
        INSERT INTO Archivage (arIdEleve, arIdFormateur, arAction, arDate)
        VALUES (NEW.eIdUtilisateur, NEW.eIdFormateur, 'ARCHIVAGE', NOW());
    ELSEIF OLD.eArchivage = 1 AND NOT (NEW.eArchivage <=> 1) THEN
        INSERT INTO Archivage (arIdEleve, arIdFormateur, arAction, arDate)
        VALUES (NEW.eIdUtilisateur, NEW.eIdFormateur, 'REACTIVATION', NOW());
    END IF;
END
```

- Il réagit **uniquement au changement de `eArchivage`**. Les autres modifications d'un élève (nom, email, formateur détaché…) ne sont pas journalisées.
- `<=>` est la comparaison de MySQL qui accepte `NULL` : un ancien `eArchivage` à NULL compte comme « non archivé ».
- Le journal est écrit **par la base**, quel que soit le programme qui archive : l'application Java, l'espace Pro PHP ou une requête SQL.
- Un trigger s'exécute avec les droits de son créateur (`DEFINER`). Les comptes de l'application n'ont donc pas besoin du droit `INSERT` sur `Archivage`.

### 3.4 Droits

| Compte | Droit sur `Archivage` | Pourquoi |
|---|---|---|
| `cpt_dir` | `SELECT` | Lire la date d'archivage dans la liste des élèves archivés |
| Autres comptes | Aucun | Le journal est écrit par le trigger |

`cpt_dir` a déjà `ALL` sur `Eleve` (`v2/privilèges_v2.sql`), ce qui suffit pour archiver et réactiver.

---

## 4. Cycle de vie d'un dossier

```
            inscription
                │
                ▼
     ┌──────────────────────┐   formateur référent   ┌──────────────────────┐
     │ actif · A_ATTRIBUER  │ ─────────────────────▶ │ actif · EN_COURS     │
     └──────────────────────┘                        └──────────────────────┘
                │                                              │
                └──────────────── Archiver ───────────────────┘
                                     │  eArchivage = 1, eEtat = TERMINE
                                     │  journal : ARCHIVAGE (+ formateur)
                                     ▼
                        ┌──────────────────────────┐
                        │ archivé · TERMINE        │
                        └──────────────────────────┘
                                     │  Réactiver
                                     │  eArchivage = 0, eEtat = EN_COURS si référent, sinon A_ATTRIBUER
                                     │  journal : REACTIVATION
                                     ▼
                              retour à l'état actif

     À tout moment : Supprimer = suppression définitive (dossier, mot de passe, leçons, journal).
```

| Opération | Possible si | Refusée si |
|---|---|---|
| Archiver | L'élève est actif et appartient à l'auto-école du Directeur | Élève déjà archivé, d'une autre auto-école, ou id qui n'est pas un élève |
| Réactiver | L'élève est archivé et appartient à l'auto-école | Élève actif, ou d'une autre auto-école |
| Supprimer | L'utilisateur appartient à l'auto-école | Autre auto-école, ou soi-même |

---

## 5. Effets de l'archivage sur l'application

| Fonction | Élève archivé |
|---|---|
| Liste des élèves (les deux IHM) | Absent ; visible dans la vue « Archivés » / « Élèves archivés » |
| Liste des formateurs | Non compté dans « Élèves » et absent de « Élèves assignés » |
| Tableau de bord | Ignoré : ni « sans référent », ni « sans leçon depuis 30 jours », ni anomalie « inscrit sans leçon » |
| Saisie d'une leçon | **Refusée**, avec le message « Cet élève est archivé : réactivez son dossier avant de lui planifier une leçon. ». Il n'apparaît pas non plus dans la liste des élèves de la fenêtre de saisie. |
| Planning et recherche | Ses leçons déjà enregistrées restent visibles : elles font partie de l'historique |
| Connexion de l'élève | Inchangée : l'archivage ne bloque pas son compte |
| Suppression | Possible (la v3 la bloquait) ; elle efface aussi ses lignes de journal |
| Suppression de son ancien formateur référent | L'élève archivé et son journal sont conservés ; `arIdFormateur` passe à NULL |

---

## 6. Code Java

| Couche | Élément | Rôle |
|---|---|---|
| `model/Eleve` | `etat`, `dateArchivage`, `archivage` | État de formation, date du dernier archivage (lue dans le journal), marque |
| `dao/EleveDao` | `archiver(c, idEleve, idAutoEcole)` | `UPDATE Eleve SET eEtat = 'TERMINE', eArchivage = 1` si l'élève est actif et de l'auto-école ; retourne 0 sinon |
| | `desarchiver(c, idEleve, idAutoEcole)` | `eArchivage = 0`, état recalculé (`EN_COURS` / `A_ATTRIBUER`) si l'élève est archivé et de l'auto-école |
| | `listerArchives(c, idAutoEcole)` | Élèves archivés avec auto-école, formateur référent, état, nombre de leçons et date du dernier archivage (`MAX(arDate)` des lignes `ARCHIVAGE`) |
| | `estArchive(c, idEleve)` | Utilisé par la saisie des leçons |
| | `listerParAutoEcole`, `listerSuivi` | Excluent les archivés (`eArchivage = 0 OR eArchivage IS NULL`) |
| `dao/FormateurDao` | `listerParAutoEcole` | Ne compte pas les élèves archivés |
| `service/GestionService` | `archiverEleve(uId)` | Directeur seulement ; message « Élève introuvable dans votre auto-école, ou déjà archivé. » si rien n'est modifié |
| | `desarchiverEleve(uId)` | Directeur seulement ; message « Élève archivé introuvable dans votre auto-école. » |
| | `listerElevesArchives()` | Directeur seulement |
| `service/LeconService` | `controlerAvantEcriture` | Refuse une leçon pour un élève archivé |

Le cloisonnement entre auto-écoles (RG-05) est fait **dans la requête SQL** (`eIdUtilisateur IN (SELECT uId FROM Utilisateur WHERE uIdAutoEcole = ?)`), comme pour les leçons.

---

## 7. Écrans

### IHM moderne : Gestion > Élèves

Un sélecteur **Actifs / Archivés** à côté de la recherche :
- **Actifs** : liste habituelle, avec le bouton **Archiver** (confirmation) ;
- **Archivés** : nom, prénom, email, formateur référent, date d'archivage, nombre de leçons ; boutons **Réactiver** (confirmation) et **Supprimer**.

![Élèves archivés, IHM moderne](../ihm/captures/10-eleves-archives.png)

### IHM classique : Gestion > Élèves et formateurs

La liste « Afficher les » propose **Élèves**, **Formateurs** et **Élèves archivés** :
- bouton **Archiver** pour les élèves ;
- bouton **Réactiver** pour les élèves archivés.

![Élèves archivés, IHM classique](../ihm/captures/11-classique-archives.png)

---

## 8. Installation

Sur une base `devdb` en v2 (voir [ARCHITECTURE.md §6](../architecture/ARCHITECTURE.md#6-base-de-données)), avec un compte administrateur :

```
mysql -u root -p devdb < docs/DOC-SLAM/SQL/devdb/v4/archivage_v4.sql
```

Le script :
1. ajoute `Eleve.eEtat` et l'initialise (`TERMINE` pour les archivés, `EN_COURS` pour ceux qui ont un référent) ;
2. crée la table `Archivage` si elle n'existe pas, et ajoute `arAction` ;
3. remplace les clés étrangères de la v3 ;
4. remplace le trigger `trg_eleve_etat` (v3) par `trg_eleve_archivage` ;
5. donne `SELECT` sur `Archivage` à `cpt_dir`.

Le script ne choisit pas la base lui-même : sélectionner `devdb` avant de l'exécuter (dans phpMyAdmin, ou comme ci-dessus en ligne de commande). Il **peut être relancé sans erreur** grâce aux clauses `IF [NOT] EXISTS` de MariaDB. Sous MySQL 8, qui ne les accepte pas toutes, retirer ces clauses et ne lancer que les étapes non faites.

Vérifications :

```sql
SHOW TRIGGERS FROM devdb LIKE 'Eleve';                 -- trg_eleve_archivage
SHOW CREATE TABLE Archivage;                            -- arAction, CASCADE / SET NULL
SHOW GRANTS FOR 'cpt_dir'@'%';                          -- SELECT ON devdb.Archivage
```

---

## 9. Tests

`service/ArchivageServiceTest` : **18 tests** sur la base H2 de test.

| Thème | Tests |
|---|---|
| Archiver | `archiverUnEleve`, `lArchivageEstJournaliseAvecLeFormateurReferent`, `toutesLesDonneesSontConservees`, `listeDesArchivesAvecDateEtReferent`, `archiverDeuxFoisRefuse` |
| Cloisonnement et droits | `reserveAuDirecteur`, `archiverHorsDeSonAutoEcoleRefuse`, `archiverUnFormateurRefuse`, `archivesDeSonAutoEcoleSeulement`, `reactiverHorsDeSonAutoEcoleRefuse` |
| Réactiver | `reactiverUnEleve`, `reactiverSansReferentDonneAAttribuer`, `reactiverUnEleveActifRefuse` |
| Journal | `historiqueCompletDuDossier`, `lesAutresModificationsNeSontPasJournalisees` |
| Effets | `pasDeLeconPourUnEleveArchive`, `supprimerUnEleveArchive`, `supprimerLeFormateurReferentDUnArchive` |

S'y ajoutent deux tests écrits lors de la fusion avec la branche `eleve-formateur` :
- `GestionServiceTest.lesElevesArchivesNApparaissentPas` ;
- `TableauDeBordServiceTest.lesElevesArchivesNeSontPasSignales`.

**Le trigger en test.** H2 n'exécute pas les triggers écrits en SQL MySQL : il appelle une classe Java. `src/test/java/fr/easy2drive/gestion/TriggerArchivageH2` reproduit exactement la règle de `trg_eleve_archivage`, et `schema-test.sql` la déclare sur `Eleve`. **Si le trigger MySQL change, cette classe doit changer aussi.** Le trigger SQL lui-même se vérifie en recette manuelle (scénario M-16 de [TESTS.md](../tests/TESTS.md)).

---

## 10. Historique : de la v3 à la v4

La première version (v3, pull request « bouton archivage élève et trigger archivage élève ») posait les bases : la colonne `eEtat`, la table `Archivage`, le trigger et le bouton « Archiver ». La v4 l'a corrigée et complétée :

| v3 | Problème | v4 |
|---|---|---|
| Trigger sur `eEtat = 'TERMINE'` | Une formation terminée sans archivage créait une ligne d'archive ; une réactivation n'était pas visible | Trigger sur `eArchivage`, dans les deux sens (`arAction`) |
| `arIdFormateur` toujours NULL | Le formateur référent était perdu | `NEW.eIdFormateur` |
| `fk_archi_eleve` en `RESTRICT` | Supprimer un élève archivé échouait (cascade bloquée), avec un message trompeur | `ON DELETE CASCADE` |
| `fk_archi_formateur` en `RESTRICT` | Supprimer un formateur cité dans le journal aurait échoué | `ON DELETE SET NULL` |
| `archiver` sans filtre d'auto-école dans la requête | Contrôle fait en Java avant, sans vérifier qu'il s'agit d'un élève actif ; aucun retour si rien n'était modifié | Filtre dans la requête, refus explicite (déjà archivé, autre auto-école, pas un élève) |
| Pas de réactivation | Le dossier n'était pas « exploitable pour un retour » | `desarchiver`, bouton « Réactiver », vue des archivés |
| Leçons possibles pour un archivé | Incohérence avec le planning | Saisie refusée |
| Aucun test, base de test sans `eEtat` ni `Archivage` | Aucune protection contre les régressions | 18 tests, trigger reproduit en H2 |

---

## 11. Limites et points d'attention

- **La suppression reste définitive** : supprimer un élève archivé efface aussi son journal. Pour garder un historique même après suppression, il faudrait copier le dossier dans une table d'archive, ou passer `arIdEleve` en NULL au lieu de supprimer.
- **`eEtat` n'évolue qu'avec l'archivage et la réactivation.** `EleveDao.changerEtat` existe mais aucun écran ne l'utilise ; l'état ne passe pas automatiquement à `EN_COURS` quand on attribue un formateur. Le suivi complet de l'état de formation relève de la fiche élève, en cours dans l'équipe.
- **Le compte de l'élève n'est pas bloqué** à l'archivage : il peut toujours se connecter.
- **Scripts v3** (`devdb_v3.sql`, `privileges_v3.sql`, `trigger_archivage.sql`) : conservés pour l'historique. `devdb_v3.sql` crée la structure complète, mais son trigger `trg_eleve_etat` est l'ancienne version : **exécuter `v4/archivage_v4.sql` après** pour le remplacer et corriger les clés étrangères. `privileges_v3.sql` crée aussi un compte `cpt_secr` (secrétariat), que l'application n'utilise pas encore.
