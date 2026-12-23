# CLAUDE.md — Écrire les tests JUnit d'Easy2Drive Gestion

Ce fichier est le prompt qui a servi à générer la suite de tests. Claude Code le charge automatiquement dès qu'il travaille dans `src/test/`. Il s'applique à toute création ou modification de test.

Documentation associée : `docs/tests/TESTS.md` (stratégie, jeu d'essai, recette) et `docs/regles-gestion/REGLES-GESTION.md` (règles RG-xx et RP-xx, avec les tests qui les couvrent).

---

## Mission

Écris des tests JUnit 5 qui vérifient **chaque fonctionnalité** et **chaque règle de gestion** de l'application, pour détecter toute régression à chaque modification avec `mvnw test`.

- Teste **les services** (`service/`), les utilitaires (`util/`), la session (`session/`) et le choix du compte MySQL (`config/`).
- Ne teste **pas** les écrans JavaFX (hors périmètre du projet) : ils relèvent de la recette manuelle.
- Ne modifie **pas** le code de l'application pour le rendre testable, sauf pour passer une méthode `private` en visibilité paquet (`static` si c'est un calcul pur). Si un test révèle un bug, signale-le au lieu de l'adapter au comportement fautif.

## Base de test

Les tests ne touchent **jamais** la vraie base `devdb` et n'ont pas besoin de MySQL.

- Dépendance `com.h2database:h2` en `scope test` dans le `pom.xml`.
- `src/test/resources/db.properties` remplace celui de `src/main/resources` pendant les tests : URL `jdbc:h2:mem:devdb;MODE=MySQL;DB_CLOSE_DELAY=-1` et les 4 comptes `cpt_auth`, `cpt_dir`, `cpt_for`, `cpt_ele`. `config/Database` n'est pas modifié : il lit ce fichier comme d'habitude.
- `src/test/resources/schema-test.sql` reproduit le schéma réel (`docs/DOC-SLAM/SQL/devdb/v0/export_v0.sql` + `Lecon` de `v2/update_devdb_v2.sql`) avec **les mêmes contraintes UNIQUE et les mêmes `ON DELETE CASCADE`**, crée les comptes `cpt_dir`, `cpt_for`, `cpt_ele`, puis insère le jeu d'essai.
- **Si le schéma réel évolue, mets à jour `schema-test.sql` dans le même commit.**
- **Triggers** : H2 n'exécute pas les triggers écrits en SQL MySQL. Chaque trigger de la base est reproduit par une classe Java de test qui implémente `org.h2.api.Trigger` (par exemple `TriggerArchivageH2` pour `trg_eleve_archivage`), déclarée dans `schema-test.sql` (`CREATE TRIGGER … CALL 'classe'`). Elle doit appliquer exactement la même règle que le script SQL.
- Un outil jetable (capture d'écran, par exemple) se nomme **sans** le suffixe `Test` : Maven ne l'exécute alors pas avec les autres tests.

### Jeu d'essai

Deux auto-écoles (Dijon = 1, Beaune = 2), chacune avec un directeur, un formateur, un élève rattaché à ce formateur, et une leçon le 20/11/2026 de 9h00 à 10h00. Les ids sont des constantes de `BaseDeTest` : `AE_DIJON`, `DIR_DIJON`, `FOR_DIJON`, `ELE_DIJON`, `LECON_DIJON`, et leurs équivalents `…_BEAUNE`. Mot de passe de tous les comptes : constante `MDP` (`Test1234!`), renouvelé le jour du test.

### `BaseDeTest`

Les classes qui touchent la base **étendent** `fr.easy2drive.gestion.BaseDeTest`, qui :
- avant chaque test : `DROP ALL OBJECTS`, rejoue `schema-test.sql`, insère un `MotDePasse` pour chaque utilisateur, ferme la `Session` ;
- après chaque test : ferme la `Session` ;
- fournit `connecterDirecteurDijon()`, `connecterDirecteurBeaune()`, `connecterFormateurDijon()`, `connecterEleveDijon()` ;
- fournit `compter(sql, params…)`, `valeur(sql, params…)` et `executer(sql, params…)` pour lire et préparer la base avec le compte administrateur de test, indépendamment du code testé.

## Ce qu'il faut couvrir

Pour **chaque méthode publique de service**, écris au minimum :

1. **Le cas nominal**, et vérifie le résultat **en base** avec `compter`/`valeur` (pas seulement l'absence d'exception).
2. **Le contrôle du rôle** : un rôle non autorisé reçoit une `ServiceException`.
3. **Chaque validation** : champ vide, format invalide, valeur hors limites → `ServiceException`, et rien n'est écrit en base.
4. **Le cloisonnement (RG-05)** : connecté comme directeur de Dijon, lire, modifier ou supprimer une donnée de Beaune échoue, **et la donnée de Beaune est inchangée en base**.
5. **Les transactions** : quand une opération écrit dans plusieurs tables, provoque une erreur sur la deuxième écriture (doublon de NEPH, de login…) et vérifie que la première a été annulée.
6. **Les cascades** : après une suppression, vérifie ce qui doit disparaître **et ce qui doit rester** (par exemple les élèves d'un formateur supprimé).

Pour **chaque règle pure** (méthode `static`), teste les cas limites : bornes exactes (89/90 jours, leçon qui finit pile à minuit, deux leçons qui se touchent sans se recouvrir), valeurs nulles, saisies mal formées.

Couverture attendue, par classe :

| Classe de test | À vérifier |
|---|---|
| `config/DatabaseTest` | `SELECT CURRENT_USER()` renvoie le bon compte pour : aucune session, Directeur, Formateur, Élève, rôle inconnu ; `getConnexionAuthentification()` toujours `cpt_auth` |
| `session/SessionTest` | Ouvrir, fermer, `estDirecteur` par rôle, `exigerConnexion` et les getters qui lèvent sans session, `majIdentite` |
| `util/PasswordUtilTest` | Hash `$2y$` produit par PHP vérifié, hash du jeu d'essai, hash invalide sans exception, `hacher` en `$2y$10$` de 60 caractères, sel aléatoire, complexité (chaque critère manquant), `libelleForce` à chaque niveau |
| `service/ValidationTest` | `obligatoire` (espaces retirés, vide, null), `email`, `facultatif`, `traduire` (doublon 1062 et autre erreur) |
| `service/AuthServiceTest` | Connexion de chaque rôle et contenu de la session, mauvais mot de passe, login inconnu, champs vides, compte sans mot de passe, déconnexion, expiration (règle pure + date lue en base : aujourd'hui, 100 jours, NULL), renouvellement (réussite, ancien mot de passe refusé, hash `$2y$10$`, confirmation différente, complexité insuffisante) |
| `service/ProfilServiceTest` | Modification et mise à jour de la session, chaque rôle, seul son compte est modifié, validations, email déjà pris, sans connexion |
| `service/GestionServiceTest` | Rôle, listes limitées à l'auto-école, inscription élève et formateur (puis connexion avec le nouveau compte), champs obligatoires, doublons avec annulation, NEPH vide → NULL, préfixe `AUTH-`, chargement/modification/suppression hors auto-école refusés, suppression d'un élève (fiche, mot de passe, leçons), d'un formateur (élèves détachés mais conservés), de soi-même refusée |
| `service/LeconServiceTest` | Chevauchements (recouvrement, inclusion, leçons qui se suivent, autre jour, même élève, même formateur, couple différent, leçon modifiée ignorée), validation, lecture de l'heure et de la durée, rôle, liste triée et limitée à l'auto-école, ajout (id généré), conflit refusé, élève ou formateur d'une autre auto-école refusé, formateur qui n'en est pas un, modification, déplacement vers un créneau occupé, modification/suppression hors auto-école, suppression d'une leçon inexistante ; recherche par période (bornée, ouverte, sans critère), par élève, par formateur, combinée, jamais hors de l'auto-école, période inversée refusée ; formateurs disponibles (occupé, libre, leçon modifiée ignorée, autre auto-école exclue, créneau incomplet) et la règle `disponibles` sans base |
| `service/TableauDeBordServiceTest` | Règles sans base aux bornes (`sansLeconDepuis` : 29/30 jours, jamais de leçon selon l'inscription ; `inscritsSansLecon` : 30/31 jours, une leçon prévue suffit ; `chevauchements` : même formateur, même élève, leçons qui se suivent, autre jour) ; avec la base : rôle, leçons du jour limitées à l'auto-école et triées, prochaines leçons à partir de demain et limitées à 10, élèves sans référent, sans leçon depuis 30 jours (date de calcul passée en paramètre), anomalies (chevauchement inséré directement en SQL, chevauchement passé ignoré, inscrit sans leçon), aucune anomalie sur le jeu d'essai, élèves archivés ignorés |
| `service/ArchivageServiceTest` | Rôle ; archiver (marque, état `TERMINE`, disparition des listes, présence dans les archivés) ; journal (une ligne `ARCHIVAGE` avec le formateur référent et la date ; historique archivage → réactivation → archivage ; aucune ligne pour une autre modification) ; toutes les données conservées (identité, NEPH, adresse, référent, mot de passe, leçons) ; refus (déjà archivé, autre auto-école, id d'un formateur) ; réactiver (état `EN_COURS` ou `A_ATTRIBUER`, ligne `REACTIVATION`, retour dans la liste ; élève actif ou d'une autre auto-école refusé) ; leçon refusée pour un archivé ; suppression d'un archivé (journal supprimé) et de son ancien formateur (journal conservé, formateur à NULL) |

## Conventions

- Un fichier `XxxTest` par classe testée, **dans le même package** qu'elle.
- Noms de méthodes **en français**, qui décrivent le comportement attendu : `creneauDejaPrisRefuse`, `supprimerUnFormateurGardeSesEleves`.
- Un commentaire court seulement quand le *pourquoi* n'est pas évident (`// sel aléatoire : …`).
- Assertions JUnit 5 standard (`assertEquals`, `assertTrue`, `assertThrows`…), sans bibliothèque supplémentaire.
- Messages d'assertion en français quand ils aident à comprendre un échec : `assertEquals(avant, compter(...), "transaction annulée")`.
- Aucune dépendance entre tests, aucun ordre d'exécution supposé.
- Les dates « relatives » (expiration) se calculent depuis `LocalDate.now()` ; les dates fixes viennent du jeu d'essai.

## Vérification

1. `mvnw test` : tous les tests passent (`BUILD SUCCESS`).
2. Un test qui passe du premier coup doit pouvoir échouer : en cas de doute, casse volontairement la règle dans le code, vérifie que le test devient rouge, puis annule.
3. Mets à jour `docs/tests/TESTS.md` (nombre de tests par classe, compte rendu) et la liste des tests de la règle concernée dans `docs/regles-gestion/REGLES-GESTION.md`.
