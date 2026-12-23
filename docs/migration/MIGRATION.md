# Migration de l'espace Pro PHP vers Easy2Drive Gestion (Java)

> **Ce document est l'historique de la phase 1** : la reprise à l'identique de l'espace Pro PHP sur la base v0 (inventaire des pages, bugs corrigés, décisions). Il reste valable pour comprendre l'existant.
> **Le périmètre actuel est fixé par le [cahier des charges de la mission 3](../CAHIER-DES-CHARGES.md)**, qui autorise l'évolution du schéma (EX-02) : les mentions « v1 hors périmètre » ci-dessous concernent la phase 1 seulement. L'avancement est suivi dans le [README](../../README.md).

> - **Projet PHP analysé** : `Easy2Drive---G1` (commit `3391d40`). Il n'est pas modifié (EX-01).
> - **Documentation de la base** : schémas et scripts SQL dans [docs/DOC-SLAM/](../DOC-SLAM/). Les chemins `DOC-SLAM/…` ci-dessous sont relatifs à `docs/`.
> - **Projet Java** : ce dépôt. Architecture : [architecture/ARCHITECTURE.md](../architecture/ARCHITECTURE.md).
> - **Consignes de travail** : [docs/CLAUDE.md](../CLAUDE.md).

---

## Décisions validées

> **L'application Java reproduit uniquement ce que fait le projet PHP actuel, sur la base v0.** Les leçons, le planning, le tableau de bord enrichi et l'archivage relèvent de la v1 (améliorations futures, §9). Le journal RGPD est reporté.

| Sujet | Décision |
|---|---|
| Périmètre | Reprise **à l'identique** des pages PHP (§1). Aucune modification de schéma. |
| Base de référence | **`devdb`** (décision du 2026-11-13), avec le schéma de `DOC-SLAM/SQL/devdb/v0` (§2.1). |
| Comptes MySQL | **Ceux de la documentation** (`privilege.sql`), choisis **selon le rôle comme dans `Database.php`** : `cpt_auth` sans session et pour `MotDePasse`, puis `cpt_dir`, `cpt_for` ou `cpt_ele` selon le rôle (§4.3). Ils sont renseignés dans `db.properties`. |
| Suppression | `DELETE FROM Utilisateur`, comme en PHP. Les `ON DELETE CASCADE` de la base suppriment MotDePasse, Eleve et Formateur. |
| Journal RGPD (`bdRgpdLog`) | **Reporté** : il sera traité plus tard. Le PHP ne l'alimente pas (§5). |
| Mots de passe | bcrypt compatible avec `password_hash`/`password_verify` (§3). Expiration à 90 jours, renouvellement forcé et règle de complexité, comme en PHP. |

### Écrans Java (correspondance stricte avec le PHP)

| PHP | Java | Contenu |
|---|---|---|
| `index.php` | `App` | Ouvre `LoginView` |
| `login.php` | `LoginView` | Login, Mot de passe, « Se connecter », « Identifiants incorrects. » |
| `header.php` + `introPage.php` | `MainView` | Accueil, Mon profil, Gestion (Directeur seulement), Déconnexion ; « Bonjour, Prénom Nom », rôle · auto-école |
| `accueil.php` | `AccueilView` | Message selon le rôle ; « Gestion des utilisateurs » pour le Directeur ; contrôle d'expiration du mot de passe |
| `gestion.php` | `GestionView` | Filtre Élèves/Formateurs, « Filtrer », tableau (Nom, Prénom, Email, Auto-école, N° Autorisation), « Modifier », « Supprimer » ; formulaire d'ajout (sections Élève et Formateur), « Valider l'inscription » |
| `updateUser.php` / `updateFormateur.php` | `UtilisateurFormView` | Nom, Prénom, Email, « Valider les modifications » |
| `delete.php` | « Supprimer » dans `GestionView` | Confirmation, puis `DELETE` |
| `profil.php` | `ProfilView` | Prénom, Nom, Email, Auto-école ; « Modifier le mot de passe », « Modifier vos informations » |
| `updateProfil.php` | `UpdateProfilView` | Nom, Prénom, Email, « Valider les modifications » |
| `renouvellement.php` | `RenouvellementView` | Bandeau d'expiration, nouveau mot de passe, confirmation, force, « Valider » |
| `logout.php` | « Déconnexion » | Vide la `Session`, puis `LoginView` |
| : (v2, voir §10) | `LeconView` | « Leçons » (Directeur) : tableau des leçons, « Supprimer » ; formulaire Élève, Formateur, Date, Heure, Durée ; « Ajouter la leçon », « Enregistrer la modification », « Vider le formulaire » |
| `test.php` | : | Page de test, non reprise |

---

## 1. Inventaire page par page

### 1.1 Pages (`vue/` et racine)

| Fichier PHP | Rôle | Formulaires, boutons, actions | Requêtes SQL (`controleur/databaseFonctions.php`) | Écran Java |
|---|---|---|---|---|
| `index.php` | Point d'entrée | Redirection vers `vue/login.php` | : | `App` |
| `vue/login.php` | Connexion | **Login**, **Mot de passe**, **« Se connecter »**, message « Identifiants incorrects. ». Si une session existe déjà : `accueil.php`. | `getCredentials` (`database.cfg`, §4.1) | `LoginView` |
| `vue/logout.php` | Déconnexion | `session_destroy()`, puis `login.php` | : | Bouton « Déconnexion » |
| `vue/accueil.php` | Accueil selon le rôle | Contrôle d'expiration du mot de passe (90 jours), avec renvoi vers `renouvellement.php`. Directeur : bouton **« Gestion des utilisateurs »**. Formateur et Élève : message de bienvenue. | `SELECT mDateRenouvellement FROM MotDePasse WHERE mIdUtilisateur = :id` | `AccueilView` |
| `vue/gestion.php` | Gestion des utilisateurs | **Filtre** : « Afficher les : Élèves / Formateurs » et **« Filtrer »**. **Tableau** : Nom, Prénom, Email, Auto-école, N° Autorisation (formateurs). Par ligne : **« Modifier »** et **« Supprimer »** (confirmation JS). **Ajout** : Nom, Prénom, Login, Mot de passe, Email, Auto-école (affichée ; id en champ caché), **Rôle** (Élève/Formateur). Section Formateur : N° d'autorisation, préfixé `AUTH-`. Section Élève : date de naissance, NEPH, rue, CP, ville. **« Valider l'inscription »**. | **Liste F** : `SELECT uId,uNom,uPrenom,uEmail,aRaisonSociale,fNumeroAutorisation FROM Utilisateur u JOIN AutoEcole a ON u.uIdAutoEcole=a.aId JOIN Formateur f ON u.uId=f.fIdUtilisateur WHERE u.uIdAutoEcole=:idAuto`<br>**Liste E** : idem avec `JOIN Eleve e ON u.uId=e.eIdUtilisateur`<br>**Ajout** : `INSERT INTO Utilisateur (uNom,uPrenom,uLogin,uEmail,uIdAutoEcole)`, puis `INSERT INTO Formateur (fIdUtilisateur,fNumeroAutorisation)` ou `INSERT INTO Eleve (eIdUtilisateur,eDateNaissance,eRue,eCodePostal,eVille,eDateInscription=CURRENT_DATE(),eNEPH)`, puis, **sur une 2ᵉ connexion avec le compte par défaut**, `INSERT INTO MotDePasse (mIdUtilisateur,mMdp)` | `GestionView` |
| `vue/updateUser.php` | Modifier un élève | Nom, Prénom, Email (non pré-remplis), **« Valider les modifications »** ; `uId` en GET | `UPDATE Utilisateur SET uNom=:nom,uPrenom=:prenom,uEmail=:email WHERE uId=:id` | `UtilisateurFormView` |
| `vue/updateFormateur.php` | Modifier un formateur | Mêmes champs ; le paramètre `num_autorisation` est ignoré | Même `UPDATE` | `UtilisateurFormView` |
| `vue/delete.php` | Supprimer | Exécuté directement par GET `uId` | `DELETE FROM Utilisateur WHERE uId=:id` | « Supprimer » de `GestionView` |
| `vue/profil.php` | Mon profil | Prénom, Nom, Email, Auto-école (lus en session) ; **« Modifier le mot de passe »**, **« Modifier vos informations »** | : | `ProfilView` |
| `vue/updateProfil.php` | Modifier ses informations | Nom, Prénom, Email, **« Valider les modifications »** | `UPDATE Utilisateur …` avec `$_GET['uId']`, jamais transmis (bug §7) | `UpdateProfilView` |
| `vue/renouvellement.php` | Changer son mot de passe | Bandeau d'expiration, **Nouveau mot de passe** et **Confirmation** (minlength 12), jauge de force, **« Valider »** | `UPDATE MotDePasse SET mMdp=:mdp, mDateRenouvellement=CURRENT_DATE() WHERE mIdUtilisateur=:id` (compte par défaut) | `RenouvellementView` |
| `vue/test.php` | « Hello World! » | : | : | : |

### 1.2 Partielles, contrôleurs, modèle

| Fichier | Rôle | Équivalent Java |
|---|---|---|
| `partielles/introPage.php`, `profilPage.php` | Garde d'authentification, en-tête « Bonjour, … » | `Session.exigerConnexion()`, en-tête de `MainView` |
| `partielles/header.php` | Navigation : Accueil, Mon profil, Gestion (Directeur), Déconnexion | Barre de `MainView` |
| `partielles/footer.php`, `bootstrap.js`, `style/`, `images/` | Présentation | : |
| `controleur/sessionFonctions.php` | Authentification, session, `verifUpdatePassword` | `AuthService`, `Session`, `PasswordUtil` |
| `controleur/databaseFonctions.php` | Requêtes. `get_eleve_infos()` et `update_eleve_profil()` ne sont jamais appelées. | `dao/*`, `GestionService`, `ProfilService` |
| `modele/Database.php` + `database.cfg` | PDO ; compte MySQL choisi selon le rôle (§4.3) | `config/Database` + `db.properties` |
| `modele/classesMetiers/*` | POJO Utilisateur, Eleve, Formateur | `model/*` |

---

## 2. Schéma de la base (source : `DOC-SLAM/`)

### 2.1 `devdb` : schéma en place (`devdb/v0/devdb_v0.1/creation_bdd_v0.sql` et `devdb/v0/export_v0.sql`)

```
AutoEcole   (aId INT AI PK, aRaisonSociale VARCHAR(255), aRue VARCHAR(255),
             aCodePostal VARCHAR(10), aVille VARCHAR(100))                        -- tous NOT NULL
Utilisateur (uId INT AI PK, uLogin VARCHAR(50) UNIQUE, uNom VARCHAR(100), uPrenom VARCHAR(100),
             uEmail VARCHAR(255) UNIQUE, uIdAutoEcole INT → AutoEcole(aId),
             uDirecteur TINYINT NULL DEFAULT 0)
Eleve       (eIdUtilisateur INT PK → Utilisateur(uId), eDateNaissance DATE NOT NULL,
             eRue VARCHAR(255) NOT NULL, eCodePostal VARCHAR(10) NOT NULL, eVille VARCHAR(100) NOT NULL,
             eDateInscription DATE NULL DEFAULT current_timestamp(),
             eNEPH VARCHAR(20) NULL UNIQUE, eIdFormateur INT NULL → Formateur(fIdUtilisateur))
Formateur   (fIdUtilisateur INT PK → Utilisateur(uId), fNumeroAutorisation VARCHAR(50) NOT NULL UNIQUE)
MotDePasse  (mIdUtilisateur INT NOT NULL → Utilisateur(uId), mMdp VARCHAR(255) NULL,
             mDateRenouvellement DATE NULL)                                       -- aucune clé primaire
```

Clés étrangères (`export_v0.sql`), **toutes en `ON DELETE CASCADE`** :

| Contrainte | Colonne → référence | Effet d'un `DELETE` |
|---|---|---|
| `Utilisateur_ibfk_1` | `Utilisateur.uIdAutoEcole → AutoEcole.aId` | Supprimer une auto-école supprime ses utilisateurs |
| `Eleve_ibfk_1` | `Eleve.eIdUtilisateur → Utilisateur.uId` | : |
| `Formateur_ibfk_1` | `Formateur.fIdUtilisateur → Utilisateur.uId` | : |
| `MotDePasse_ibfk_1` | `MotDePasse.mIdUtilisateur → Utilisateur.uId` | : |
| `fk_formateur_eleve` | `Eleve.eIdFormateur → Formateur.fIdUtilisateur` | **Attention** : **supprimer un formateur supprime la ligne Eleve de tous ses élèves**. Leur compte Utilisateur reste, sans profil (bug §7) |

**Jeu d'essai** (`jeu_essaie_v0.sql`, `Jeux_Données_V0.sql`) :
- 5 auto-écoles ;
- 5 directeurs (uId 1 à 5), 12 formateurs (6 à 17), 30 élèves (18 à 47) ;
- login au format `Prenom.InitialeNom` (par exemple `Sophie.M`) ;
- mot de passe commun avec le hash bcrypt `$2y$10$…` et `mDateRenouvellement` à NULL, donc **renouvellement forcé à la première connexion**.

### 2.2 `devdb` v1 : hors périmètre

`mcd_v1.png`, `mcd_v1.drawio` et `devdb/v1/` décrivent les **améliorations futures**. Ils ne sont pas utilisés par l'application Java (voir §9).

### 2.3 `bdRgpdLog` v0 : base de journalisation RGPD (`bdRgpdLog/v0/patch_v0.sql`, `schémaRgpdLog.png`)

Base **séparée** de `devdb`, avec une seule table :

```
Evenement (id INT AI PK, loginUser VARCHAR(50) NOT NULL, ipUser VARCHAR(16) NOT NULL,
           typeEvent VARCHAR(20) NOT NULL, tableCible VARCHAR(20) NOT NULL, date DATE NOT NULL)
```

Écart : le diagramme nomme les colonnes `loginUtilisateur` et `ipUtlisateur`, le script `loginUser` et `ipUser`. **C'est le script qui fait foi.**

### 2.4 Écarts entre les sources (v0)

| Élément | DOC-SLAM v0 (SQL) | Autre source | Remarque |
|---|---|---|---|
| Nom de la base | **`devdb`** (confirmé) | `testE2D` dans `database.cfg` et `privilegetest.sql` (base de test) | Les scripts de privilèges visent `devdb`. |
| Script du dépôt PHP `donnees/devdbdrive.sql` | : | Schéma sans préfixe, sans `MotDePasse`, mot de passe en clair | **Obsolète**, à ignorer |
| Colonnes de `Evenement` | `loginUser`, `ipUser` | `loginUtilisateur`, `ipUtlisateur` dans `schémaRgpdLog.png` | Le SQL fait foi |

---

## 3. Hachage des mots de passe

| Aspect | Constat |
|---|---|
| Création | `password_hash($mdp, PASSWORD_DEFAULT)` (`add_formateur`, `add_eleve`, `renouvellement.php`) |
| Vérification | `password_verify($password, $result['mMdp'])` |
| Algorithme | **bcrypt**, préfixe `$2y$`, coût 10 (confirmé par le jeu d'essai `$2y$10$…`) |
| Sel | Aléatoire, inclus dans le hash |
| Poivre | Aucun |
| Argon2 | Non utilisé |
| Complexité (`verifUpdatePassword`) | Au moins 12 caractères **et** une minuscule, une majuscule, un chiffre et un caractère `\W`. Appliquée **uniquement au renouvellement**. |
| Expiration | 90 jours après `mDateRenouvellement`. Date NULL ou ligne absente : **expiré**. |

**Java** (`util/PasswordUtil`) : jBCrypt, avec `$2y$` remplacé par `$2a$` avant `checkpw`. Les nouveaux hashs sont en `$2y$10$`. Deux tests JUnit le vérifient : l'exemple php.net et le hash du jeu d'essai `devdb`.

---

## 4. Authentification, session, rattachement à l'auto-école

### 4.1 Requête d'authentification (`getCredentials`, `database.cfg`)

```sql
SELECT u.uId, m.mMdp, u.uNom, u.uPrenom, u.uEmail, a.aRaisonSociale, u.uIdAutoEcole, u.uDirecteur,
       CASE WHEN u.uDirecteur = 1             THEN 'Directeur'
            WHEN f.fIdUtilisateur IS NOT NULL THEN 'Formateur'
            WHEN e.eIdUtilisateur IS NOT NULL THEN 'Eleve'
            ELSE 'Utilisateur' END AS role
FROM Utilisateur u
JOIN AutoEcole a       ON u.uIdAutoEcole = a.aId
LEFT JOIN Formateur f  ON u.uId = f.fIdUtilisateur
LEFT JOIN Eleve e      ON u.uId = e.eIdUtilisateur
LEFT JOIN MotDePasse m ON u.uId = m.mIdUtilisateur
WHERE u.uLogin = :login
```

- Le **rôle** est calculé dans l'ordre Directeur > Formateur > Élève > « Utilisateur ».
- Le **rattachement à l'auto-école** passe par `Utilisateur.uIdAutoEcole`.

### 4.2 Session

- **PHP** : `$_SESSION['user'] = [id, nom, prenom, email, role, autoEcole, idautoEcole]`, avec un cookie de session qui dure le temps du navigateur (`lifetime 0`).
- **Java** : `Session` (en mémoire) contient les mêmes champs. Chaque requête du service filtre sur `Session.getIdAutoEcole()`.

### 4.3 Comptes MySQL (`modele/Database.php` et `DOC-SLAM/SQL/devdb/v0/privilege*.sql`)

Le PHP change de compte MySQL selon le rôle :

| Situation PHP | Compte (`privilegetest.sql` / `privilege.sql`) | Droits |
|---|---|---|
| Avant connexion, et toute écriture dans `MotDePasse` | `motdepasse` / `cpt_auth` | SELECT, INSERT, UPDATE sur `MotDePasse` ; SELECT sur Utilisateur, Eleve, Formateur, AutoEcole |
| Directeur | `directeur` / `cpt_dir` | ALL sur Utilisateur, Eleve, Formateur, AutoEcole ; **rien sur MotDePasse** |
| Formateur | `formateur` / `cpt_for` | SELECT, UPDATE sur Utilisateur, Eleve, Formateur ; SELECT sur AutoEcole |
| Élève | `eleve` / `cpt_ele` | Idem formateur, sauf SELECT seul sur Formateur |

C'est pour cela que `add_eleve()` et `add_formateur()` ouvrent une 2ᵉ connexion pour `MotDePasse`, ce qui rend l'inscription non atomique.

**Java reprend ce fonctionnement** (`config/Database`) :

| Opération Java | Compte utilisé | Droits nécessaires (présents dans `privilege.sql`) |
|---|---|---|
| Connexion (`getCredentials`), expiration et changement de mot de passe | `cpt_auth` (`Database.getConnexionAuthentification()`) | SELECT sur les 5 tables ; UPDATE sur MotDePasse |
| Gestion (listes, ajout, modification, suppression) | `cpt_dir` | ALL sur Utilisateur, Eleve, Formateur, AutoEcole |
| Mot de passe d'un nouvel inscrit | `cpt_auth` | INSERT sur MotDePasse |
| Modifier ses informations (profil) | Compte du rôle | UPDATE et SELECT sur Utilisateur |
| Suppression d'un utilisateur | `cpt_dir` | DELETE sur Utilisateur. La cascade vers MotDePasse ne demande aucun droit sur cette table. |

Puisqu'il y a deux comptes, l'inscription ne peut pas tenir dans une seule transaction :
1. Utilisateur, puis Eleve ou Formateur, sont enregistrés **dans une transaction** avec `cpt_dir`.
2. MotDePasse est inséré avec `cpt_auth`.
3. **Si cette insertion échoue**, l'utilisateur créé est supprimé (cascade). Il ne reste donc jamais de compte sans mot de passe, contrairement au PHP.

`db.properties` contient l'URL de `devdb` et les identifiants des 4 comptes (`db.auth.*`, `db.directeur.*`, `db.formateur.*`, `db.eleve.*`).

> Les scripts de privilèges contiennent des mots de passe en clair. Ils ne sont **pas recopiés ici**.

---

## 5. Journalisation

- Une base dédiée existe : **`bdRgpdLog.Evenement`** (§2.3), avec login, IP, type d'événement, table ciblée et date.
- **Rien ne l'alimente** : aucun trigger dans les scripts, aucun `INSERT INTO Evenement` dans le PHP, aucune variable `@…`, aucun compte MySQL avec des droits sur `bdRgpdLog`.
- **Java** : rien n'est fait non plus. Le journal est **reporté** (décision du 2026-11-13).

---

## 6. Scripts SQL existants (v0 uniquement)

| Fichier | Contenu |
|---|---|
| `DOC-SLAM/SQL/devdb/v0/devdb_v0.1/creation_bdd_v0.sql` | `CREATE TABLE` des 5 tables (sans clés étrangères) |
| `DOC-SLAM/SQL/devdb/v0/devdb_v0.1/Jeux_Données_V0.sql` | Jeu de données (47 utilisateurs) |
| `DOC-SLAM/SQL/devdb/v0/export_v0.sql` | DROP et CREATE des 5 tables, données, et **clés étrangères en CASCADE** |
| `DOC-SLAM/SQL/devdb/v0/jeu_essaie_v0.sql` | Jeu d'essai commenté (même contenu) |
| `DOC-SLAM/SQL/devdb/v0/privilege.sql` | Comptes `cpt_dir`, `cpt_for`, `cpt_ele`, `cpt_auth` sur `devdb.*` |
| `DOC-SLAM/SQL/devdb/v0/privilegetest.sql` | Comptes `directeur`, `formateur`, `eleve`, `motdepasse` sur `testE2D.*` |
| `DOC-SLAM/SQL/bdRgpdLog/v0/patch_v0.sql` | Table `Evenement` |
| `donnees/devdbdrive.sql` (dépôt PHP) | Ancien schéma, **obsolète** |

Aucun trigger, aucune vue, aucune procédure stockée.

---

## 7. Bugs du PHP et traitement en Java

| # | Bug PHP | Correction Java |
|---|---|---|
| 1 | `delete.php` sans contrôle : n'importe qui supprime n'importe quel `uId` | Directeur uniquement, utilisateur vérifié dans l'auto-école de la session, confirmation, interdiction de supprimer son propre compte |
| 2 | **Supprimer un formateur efface la fiche Eleve de tous ses élèves** (`fk_formateur_eleve` en CASCADE) | Dans la même transaction : `UPDATE Eleve SET eIdFormateur = NULL WHERE eIdFormateur = ?`, puis `DELETE`. Les élèves perdent seulement leur référent, et la confirmation le signale. |
| 3 | Gestion et modifications accessibles à tout rôle, sans filtre sur l'auto-école | Contrôle « Directeur » dans le service ; `WHERE uIdAutoEcole = ?` sur chaque `UPDATE` et `DELETE` |
| 4 | Auto-école lue dans un champ caché falsifiable | `Session.getIdAutoEcole()` |
| 5 | Inscription en 2 connexions sans contrôle : risque d'utilisateur sans mot de passe | Utilisateur et Eleve ou Formateur dans une transaction (`cpt_dir`), puis MotDePasse (`cpt_auth`). En cas d'échec, l'utilisateur est supprimé (§4.3). |
| 6 | `updateProfil.php` inopérant (`uId` jamais transmis) | Id pris dans la `Session` ; en-tête mis à jour |
| 7 | Navigation possible avec un mot de passe expiré | Navigation bloquée jusqu'au renouvellement |
| 8 | NEPH vide inséré en `''`, ce qui provoque un conflit UNIQUE dès le 2ᵉ élève sans NEPH | NEPH vide enregistré en `NULL` |
| 9 | Erreur SQL brute (`die`) | Message lisible dans une `Alert` |
| 10 | Formulaires de modification vides | Pré-remplis |
| 11 | Hash invalide : risque de plantage à la vérification | `PasswordUtil.verifier` renvoie `false` |
| 12 | `update_eleve_profil()` : `commit()` sans `beginTransaction()` | Fonction morte, non reprise |

---

## 8. Questions tranchées (2026-11-13)

| Question | Réponse |
|---|---|
| Q1 : Nom de la base | `devdb` |
| Q2 : Compte MySQL | Les comptes de la documentation, choisis selon le rôle comme en PHP (§4.3) |
| Q3 : Journal `bdRgpdLog` | Reporté : traité plus tard |

| Q4 : Documentation v1 | **Hors périmètre** : la v1 sert uniquement aux améliorations futures (§9) |

**Vérification des droits** : les `GRANT` de `privilege.sql` visent `devdb.*`. Si un compte n'a pas les droits, l'application échoue avec « command denied ». Pour vérifier les droits d'un compte : `SHOW GRANTS FOR 'cpt_dir'@'%';`.

---

## 9. Améliorations v1 (mises de côté en phase 1)

> Mises de côté pendant la phase 1. Elles font maintenant partie de la mission 3 : leur avancement est suivi dans le [README](../../README.md#avancement-par-rapport-au-cahier-des-charges) et les règles correspondantes dans [REGLES-GESTION.md](../regles-gestion/REGLES-GESTION.md).

| Source v1 | Contenu |
|---|---|
| `DOC-SLAM/Diagrammes/v1/SCHEMA_BDD/mcd_v1.png`, `mcd_v1.drawio` | Table `Lecon` (`lId`, `lIdEleve`, `lIdFormateur`, `lDate`, `lHeureDebut`, `lDuree`) et colonne `Eleve.eArchivage` |
| `DOC-SLAM/SQL/devdb/v1/privilèges_v1.sql` | Compte `admin_easydrive` et nouveaux mots de passe des comptes |
| Cahier des charges E2D-M3-CDC | Tableau de bord, planning des leçons, contrôle des chevauchements, disponibilité des formateurs, fiche élève enrichie, archivage et réactivation, traçabilité dans `bdRgpdLog` |

Points relevés pour le jour où la v1 sera traitée :
- `mMdp` en `VARCHAR(12)` dans le MCD v1, alors qu'un hash bcrypt fait 60 caractères : garder `VARCHAR(255)` ;
- `privilèges_v1.sql` n'est pas exécutable en l'état : `GRANT ALL PRIVILEGES ON` est incomplet, et `--Création` n'est pas un commentaire MySQL faute d'espace après `--`.

---

## 10. Leçons (v2) : **implémenté à la demande** (2026-11-17)

Première évolution sortie du périmètre v0, demandée explicitement. Schéma : `docs/DOC-SLAM/SQL/devdb/v2/` (`update_devdb_v2.sql` crée la table, `jeu_données_leçon_v2.sql` la remplit).

| Point | Décision |
|---|---|
| Table | `Lecon (lId AUTO_INCREMENT, lIdEleve, lIdFormateur, lDate DATE, lHeureDebut TIME, lDuree INT)`. **`lDuree` est en minutes (`INT`)** comme dans le script v2, et non en `TIME` comme dans le MCD v1. |
| Clés étrangères | `lIdEleve` → `Eleve`, `lIdFormateur` → `Formateur`, toutes deux en `ON DELETE CASCADE` : supprimer un élève ou un formateur supprime ses leçons (le message de confirmation de `GestionView` le signale). |
| Auto-école | `Lecon` n'a pas de colonne auto-école : elle est déduite du formateur (`Utilisateur.uIdAutoEcole`). Lecture, modification et suppression filtrent dessus ; à l'écriture, l'élève et le formateur doivent appartenir à l'auto-école de la session. |
| Accès | Écran « Leçons » réservé au Directeur (`cpt_dir`). Pas encore de planning côté Formateur ou Élève. |
| Règles | Champs obligatoires, durée > 0, fin avant minuit, **aucun chevauchement** avec une autre leçon du même élève ou du même formateur le même jour (contrôle fait dans une transaction). |
| Droits MySQL | `v2/privilèges_v2.sql` donne les droits sur `devdb.Lecon` (`cpt_dir` : tous ; `cpt_for` : lecture ; `cpt_ele` : lecture, ajout, modification). Les scripts plus anciens ne couvrent pas `Lecon` (« command denied »). |
| Code | `model/Lecon`, `dao/LeconDao`, `service/LeconService`, `view/LeconView`, bouton « Leçons » dans `MainView` ; tests `LeconServiceTest`. |
