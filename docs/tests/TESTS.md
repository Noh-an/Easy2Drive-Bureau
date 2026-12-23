# Tests et recette d'Easy2Drive Gestion

Les tests JUnit vérifient **à chaque modification** que toutes les fonctionnalités et règles de gestion marchent toujours. La recette manuelle complète ce qui ne peut pas être automatisé (les écrans).

- Retour au [README](../../README.md) · [Architecture](../architecture/ARCHITECTURE.md) · [Règles de gestion](../regles-gestion/REGLES-GESTION.md)
- Consignes pour écrire de nouveaux tests (prompt) : [src/test/CLAUDE.md](../../src/test/CLAUDE.md)

---

## 1. Lancer les tests

```
mvnw test            (Windows)
bash ./mvnw test     (Git Bash, Linux, macOS)
```

Un seul fichier : `mvnw test -Dtest=LeconServiceTest`. Une seule méthode : `mvnw test -Dtest=LeconServiceTest#creneauDejaPrisRefuse`.

**À lancer avant chaque commit.** Un test rouge = une fonctionnalité ou une règle cassée.

---

## 2. Stratégie

| Ce qui est testé | Comment | Exemples |
|---|---|---|
| Règles pures (calculs) | Appel direct des méthodes `static`, sans base | `LeconService.chevauchent`, `AuthService.estExpire`, `PasswordUtil.respecteComplexite` |
| Services + SQL des DAO | Base **H2 en mémoire**, en mode MySQL, recréée avant chaque test | Ajouter une leçon, supprimer un formateur, se connecter |
| Écrans JavaFX | **Non automatisé** (hors périmètre) : recette manuelle, §6 | : |

On teste **les services** (et non les DAO isolément) : un test de service exerce aussi le SQL du DAO, le contrôle des droits et la transaction, comme l'application réelle.

### Pourquoi H2 ?

- Aucun serveur MySQL nécessaire : les tests tournent sur n'importe quel poste et dans une future intégration continue (réversibilité).
- La vraie base `devdb` n'est **jamais** touchée.
- Chaque test part d'une base identique : les tests ne dépendent pas les uns des autres.
- H2 crée les 4 comptes (`cpt_auth`, `cpt_dir`, `cpt_for`, `cpt_ele`), ce qui permet de vérifier que le bon compte est utilisé pour chaque rôle.

Limite : H2 imite MySQL mais n'est pas MySQL. Une requête très spécifique à MySQL peut passer sur H2 et échouer en vrai (ou l'inverse) : la recette manuelle sur la vraie base reste nécessaire.

---

## 3. L'infrastructure de test

| Fichier | Rôle |
|---|---|
| `src/test/resources/db.properties` | Remplace celui de `src/main/resources` pendant les tests : URL H2 et 4 comptes de test (aucun secret) |
| `src/test/resources/schema-test.sql` | Schéma v0 + `Lecon` + archivage v4 (`eArchivage`, `eEtat`, table `Archivage`, trigger), avec les mêmes contraintes et cascades que `devdb`, et le jeu d'essai |
| `src/test/java/.../BaseDeTest.java` | Classe mère des tests qui touchent la base |
| `src/test/java/.../TriggerArchivageH2.java` | Équivalent Java, pour H2, du trigger MySQL `trg_eleve_archivage` (H2 n'exécute pas les triggers écrits en SQL). À garder identique au script `v4/archivage_v4.sql` |

### Jeu d'essai (`schema-test.sql`)

Deux auto-écoles, pour tester le cloisonnement (RG-05). Mot de passe de tous les comptes : `Test1234!` (constante `MDP`), renouvelé le jour du test.

| | Auto-école Dijon (`AE_DIJON = 1`) | Auto-école Beaune (`AE_BEAUNE = 2`) |
|---|---|---|
| Directeur | `DIR_DIJON = 1` : Alice Martin, login `dir1` | `DIR_BEAUNE = 4` : David Durand, `dir2` |
| Formateur | `FOR_DIJON = 2` : Bruno Bernard, `for1`, `AUTH-111` | `FOR_BEAUNE = 5` : Emma Leroy, `for2`, `AUTH-555` |
| Élève | `ELE_DIJON = 3` : Chloé Petit, `ele1`, référent `FOR_DIJON` | `ELE_BEAUNE = 6` : Félix Moreau, `ele2`, référent `FOR_BEAUNE` |
| Leçon | `LECON_DIJON = 1` : 20/11/2026, 9h00, 60 min | `LECON_BEAUNE = 2` : 20/11/2026, 9h00, 60 min |

Les nouveaux utilisateurs reçoivent un id à partir de 100, les nouvelles leçons aussi.

### Ce que fournit `BaseDeTest`

| Méthode | Rôle |
|---|---|
| *(avant chaque test)* | Vide la base H2, rejoue `schema-test.sql`, donne un mot de passe à chaque compte, ferme la session |
| `connecterDirecteurDijon()`, `connecterDirecteurBeaune()`, `connecterFormateurDijon()`, `connecterEleveDijon()` | Ouvre la `Session` comme si l'utilisateur s'était connecté |
| `compter(sql, params…)` | Exécute un `SELECT COUNT(*)` (ou une valeur numérique) et renvoie l'entier |
| `valeur(sql, params…)` | Première colonne de la première ligne |
| `executer(sql, params…)` | Modification directe, pour préparer un cas (par ex. faire expirer un mot de passe) |

Ces méthodes lisent la base avec un compte administrateur de test : elles servent à **vérifier** le résultat, indépendamment du code testé.

---

## 4. Les classes de test

**Total : 151 tests.**

| Classe | Tests | Ce qui est vérifié | Règles |
|---|---|---|---|
| `config/DatabaseTest` | 6 | Le compte MySQL utilisé pour chaque rôle, `MotDePasse` toujours via `cpt_auth` | RP-04 |
| `session/SessionTest` | 6 | Ouverture, fermeture, rôle Directeur, mise à jour de l'identité, accès refusé sans connexion | RP-03 |
| `util/PasswordUtilTest` | 7 | Hash PHP vérifié, hash produit en `$2y$10$`, sel aléatoire, complexité, jauge de force | RP-05, RP-06 |
| `service/ValidationTest` | 7 | Champs obligatoires, email, traduction des erreurs SQL | RP-07, RP-08 |
| `service/AuthServiceTest` | 17 | Connexion par rôle, refus, déconnexion, expiration, renouvellement | RP-05, RP-06 |
| `service/ProfilServiceTest` | 7 | Modifier son profil, email en double, session mise à jour | RP-10, RP-08 |
| `service/GestionServiceTest` | 22 | Listes (avec formateur référent, élèves des formateurs, élèves archivés exclus), inscription tout-ou-rien, modification, suppression, cloisonnement | RG-05, RP-03, RP-07, RP-08, RP-09 |
| `service/LeconServiceTest` | 41 | Chevauchements, validation, ajout, déplacement, annulation, recherche par critères, formateurs disponibles, cloisonnement | RG-01, RG-02, RG-03, RG-05, RP-01, RP-02, RP-12 |
| `service/TableauDeBordServiceTest` | 20 | Leçons du jour, prochaines leçons, élèves sans référent, sans leçon depuis 30 jours, anomalies (règles et calcul en base), élèves archivés exclus, cloisonnement | RP-11, RG-05 |
| `service/ArchivageServiceTest` | 18 | Archivage et réactivation : marque et état de formation, journal (avec le formateur référent), données conservées, refus (déjà archivé, autre auto-école, pas un élève), leçon refusée pour un archivé, suppressions | RG-04, RG-05 |

Le détail règle par règle (avec le nom de chaque test) est dans [REGLES-GESTION.md](../regles-gestion/REGLES-GESTION.md).

### Conventions

- Un fichier de test par classe testée, dans le **même package** (accès aux méthodes à visibilité paquet).
- Noms de méthodes en français, qui décrivent le comportement attendu : `creneauDejaPrisRefuse`, `supprimerUnFormateurGardeSesEleves`.
- Chaque test vérifie le résultat **en base** (`compter`, `valeur`), pas seulement l'absence d'exception.
- Chaque fonctionnalité a au moins un test de **cloisonnement** : le directeur de Dijon ne voit ni ne modifie rien à Beaune.

---

## 5. Correspondance avec la recette du cahier des charges

| Critère | Couverture automatique | État |
|---|---|---|
| REC-01 Création d'une leçon | `LeconServiceTest.ajouterUneLecon`, `rechercheParPeriode`, `rechercheParEleveEtFormateur` (la leçon est retrouvée par les recherches du planning jour, semaine, élève, formateur) | Fait ; affichage dans les vues à vérifier en recette manuelle (M-05, M-11) |
| REC-02 Conflit élève | `conflitSiLeMemeEleveEstDejaOccupe`, `modificationVersUnCreneauOccupeRefusee` | Fait |
| REC-03 Conflit formateur | `conflitSiLeMemeFormateurEstDejaOccupe`, `creneauDejaPrisRefuse` | Fait |
| REC-04 Cohérence avec l'espace Pro | `PasswordUtilTest.verifieUnHashProduitParPhp`, `GestionServiceTest.ajouterUnEleve` (même schéma, même hash) | Partiel : à compléter par la recette manuelle (scénario M-08) |
| REC-05 Tableau de bord | Toute la classe `TableauDeBordServiceTest` : chaque indicateur est vérifié sur un jeu de données connu | Fait ; affichage à vérifier en recette manuelle (M-12) |
| REC-06 Cloisonnement | Tous les tests `…AutreAutoEcole…` et `…SonAutoEcoleSeulement` | Fait |

### Compte rendu de la dernière exécution

| Date | Version | Résultat |
|---|---|---|
| 2026-11-17 | Commit suivant `b0fd5d9` | 99 tests, 0 échec, 0 erreur (`BUILD SUCCESS`) |
| 2026-11-17 | Tableau de bord, planning, recherche, deux IHM | 129 tests, 0 échec, 0 erreur (`BUILD SUCCESS`) |
| 2026-11-17 | Fusion avec la branche eleve-formateur (formateur référent, élèves des formateurs, archivage) | 133 tests, 0 échec, 0 erreur (`BUILD SUCCESS`) |
| 2026-11-18 | Archivage v4 : réactivation, journal corrigé ; formateur référent dans l'IHM moderne | 151 tests, 0 échec, 0 erreur (`BUILD SUCCESS`) |

À mettre à jour à chaque livraison.

---

## 6. Recette manuelle (sur la vraie base)

À dérouler avec `mvnw javafx:run`, sur une base installée selon [ARCHITECTURE.md §6](../architecture/ARCHITECTURE.md#6-base-de-données), avec le jeu d'essai (mot de passe `Test1234!`).

| # | Scénario | Résultat attendu | Résultat obtenu |
|---|---|---|---|
| M-01 | Se connecter avec un login inconnu, puis un mauvais mot de passe | « Identifiants incorrects. » | |
| M-02 | Première connexion d'un compte du jeu d'essai | Renouvellement du mot de passe imposé, navigation bloquée | |
| M-03 | Directeur : Gestion → ajouter un élève, puis se connecter avec ce compte | Élève dans la liste ; connexion possible | |
| M-04 | Directeur : supprimer un formateur qui a des élèves | Message d'avertissement ; les élèves restent, sans référent | |
| M-05 | Directeur : Leçons → ajouter une leçon sur un créneau libre | « Leçon ajoutée », visible dans le tableau | |
| M-06 | Ajouter une leçon au même formateur, à un horaire qui recouvre la précédente | Refus, message citant le formateur et l'horaire | |
| M-07 | Sélectionner une leçon, changer l'heure, « Enregistrer la modification » | Leçon déplacée | |
| M-08 | Modifier un élève dans l'application, puis consulter l'espace Pro PHP | Même donnée des deux côtés ; le mot de passe fonctionne dans les deux applications | |
| M-09 | Se connecter avec le directeur d'une autre auto-école | Aucun élève, formateur ni leçon de la première auto-école | |
| M-10 | Se connecter en formateur, puis en élève | Pas de bouton Gestion | |
| M-11 | Planning (IHM moderne) : vue Semaine, cliquer sur une leçon, puis sur un créneau libre | La leçon s'ouvre en vue Jour avec sa fiche ; le créneau libre ouvre la fenêtre de saisie à cette heure | |
| M-12 | Directeur : se connecter | Le tableau de bord s'affiche ; ses chiffres correspondent aux données (comparer avec la base) | |
| M-13 | Fenêtre de saisie : choisir un créneau où un formateur a déjà cours | Ce formateur n'est pas proposé ; le nombre de formateurs disponibles s'affiche | |
| M-14 | Filtrer le planning sur un élève ; onglet Recherche avec élève + période ; double clic sur un résultat | Seules ses leçons apparaissent ; la leçon s'ouvre dans le planning | |
| M-15 | Cliquer sur « Interface classique », puis « Nouvelle interface » | On change d'interface sans être déconnecté ; le choix est retrouvé au prochain lancement | |
| M-16 | Après `v4/archivage_v4.sql` : archiver un élève, puis `SELECT * FROM Archivage` | Une ligne ARCHIVAGE avec la date et le formateur référent ; l'élève disparaît de la liste et apparaît dans « Archivés » | |
| M-17 | Réactiver cet élève ; puis archiver un élève et essayer de lui planifier une leçon | Ligne REACTIVATION, l'élève revient dans la liste ; la leçon pour l'élève archivé est refusée avec un message clair | |

---

## 7. Jeu d'essai du tableau de bord

Script : [docs/DOC-SLAM/SQL/devdb/v4/jeu_données_dashboard_v4.sql](../DOC-SLAM/SQL/devdb/v4/jeu_données_dashboard_v4.sql).

**Prérequis** : base `devdb` avec le jeu d'essai v2 (`v2/tables_devdb_v2.sql` + `v2/jeu_données_v2.sql`, ou `v0` + `v2/update_devdb_v2.sql`) et le script `v4/archivage_v4.sql`.

Le script porte sur l'**Auto-école du Centre** (aId 1). Il supprime les leçons de ses élèves et formateurs, puis crée trois élèves (Noah Benoit, Lina Kaya, Adam Fabre) et 21 leçons, dont 20 à partir du **jeudi 19/11/2026**. Il peut être relancé.

Se connecter avec `Sophie.M` (directrice, mot de passe du jeu d'essai) **le jeudi 19/11/2026** :

| Partie du tableau de bord | Résultat attendu |
|---|---|
| Leçons du jour (6) | 08:00 Tom Garcia / Lucas Dupont · 09:00 Manon Lopez / Camille Bernard · 10:00 Axel Rodriguez / Lucas Dupont · 11:30 Océane Perez / Camille Bernard · 14:00 Raphaël Gonzalez / Camille Bernard · 16:00 Tom Garcia / Alexis Fontaine |
| Prochaines leçons | Les 10 premières des 14 leçons prévues du 20 au 26/11 |
| Élèves sans formateur référent (2) | Noah Benoit, Lina Kaya |
| Élèves sans leçon depuis au moins 30 jours (2) | Inès Martinez (dernière leçon le 01/10/2026), Noah Benoit (aucune leçon, inscrit le 20/08/2026). Lina Kaya n'y figure pas : inscrite le 10/11, depuis moins de 30 jours. |
| Anomalies (3) | Noah Benoit inscrit depuis le 20/08/2026 sans aucune leçon · chevauchement pour la formatrice Camille Bernard le 20/11 (10:00–11:00 et 10:30–11:30) · chevauchement pour l'élève Tom Garcia le 21/11 (09:00–10:00 et 09:30–10:30) |
| Élève archivé | Adam Fabre n'apparaît dans aucune liste du tableau de bord ; il est visible dans Élèves > Archivés |

Autres vérifications avec ce jeu d'essai :

| Fonction | Manipulation | Résultat attendu |
|---|---|---|
| Formateurs disponibles | Ajouter une leçon le 19/11 à 10:00 pour 1 h | Seul Alexis Fontaine est proposé |
| Planning d'un élève | Gestion > Élèves > Tom Garcia > Voir le planning | Ses leçons de la semaine, dont les deux du samedi 21/11 qui se chevauchent |
| Recherche | Élève Inès Martinez, sans période | Deux leçons : 01/10 et 26/11 |

Ouvert un autre jour, le tableau de bord se calcule par rapport à ce jour : avant le jeudi, les leçons du jeudi apparaissent dans « Prochaines leçons » et les élèves qui n'ont encore suivi aucune leçon sont listés dans « Sans leçon depuis 30 jours ».
