# Règles de gestion d'Easy2Drive Gestion

Pour chaque règle : son énoncé, l'endroit du code qui l'applique, les tests JUnit qui la vérifient et son état.

- Source des règles RG-xx : [cahier des charges E2D-M3-CDC](../CAHIER-DES-CHARGES.md#règles-de-gestion)
- Retour au [README](../../README.md) · [Architecture](../architecture/ARCHITECTURE.md) · [Tests](../tests/TESTS.md)

**État** : « Fait » (fait et testé), « Partiel » ou « À faire ».

Les noms de tests renvoient aux classes de `src/test/java/fr/easy2drive/gestion/`.

---

## 1. Règles du cahier des charges

### RG-01 : Chevauchement élève (fait)

> Un élève ne peut pas être affecté à deux leçons dont les horaires se chevauchent.

- **Définition retenue** : deux leçons du même jour se chevauchent si chacune commence avant la fin de l'autre (`début A < fin B` et `début B < fin A`). Une leçon qui commence pile à la fin d'une autre **ne** chevauche **pas**.
- **Contrôle** : à la création **et** à la modification (déplacement), sur toute la durée, dans la même transaction que l'écriture. En cas de conflit, l'enregistrement est refusé et le message indique l'élève et l'horaire de la leçon en conflit.
- **Code** : `LeconService.chevauchent`, `LeconService.premierConflit`, `LeconService.controlerAvantEcriture` ; `LeconDao.listerDuJour`.
- **Tests** (`LeconServiceTest`) : `deuxCreneauxQuiSeRecouvrentSeChevauchent`, `uneLeconInclueDansUneAutreLaChevauche`, `deuxLeconsQuiSeSuiventNeSeChevauchentPas`, `memeHeureUnAutreJourNeChevauchePas`, `conflitSiLeMemeEleveEstDejaOccupe`.

### RG-02 : Chevauchement formateur (fait)

> Un formateur ne peut pas être affecté à deux leçons dont les horaires se chevauchent.

- Même définition et même contrôle que RG-01, appliqués au formateur.
- **Code** : identique à RG-01.
- **Tests** (`LeconServiceTest`) : `conflitSiLeMemeFormateurEstDejaOccupe`, `creneauDejaPrisRefuse`, `modificationVersUnCreneauOccupeRefusee`.

### RG-03 : Disponibilité (fait)

> Un formateur est disponible lorsqu'aucune leçon qui lui est affectée ne chevauche le créneau demandé.

- **Principe** : pour un jour, une heure de début et une durée, on garde les formateurs de l'auto-école dont aucune leçon de ce jour ne chevauche le créneau (même définition que RG-01). Lors d'une modification, la leçon modifiée elle-même est ignorée.
- **Écrans** : la fenêtre « Ajouter / modifier une leçon » (IHM moderne) ne propose **que** les formateurs disponibles et se met à jour quand le jour, l'heure ou la durée change ; l'IHM classique a un bouton « Formateurs disponibles sur ce créneau ». Le contrôle RG-02 reste fait à l'enregistrement.
- **Code** : `LeconService.formateursDisponibles`, `LeconService.disponibles`.
- **Tests** (`LeconServiceTest`) : `formateurOccupeNonDisponible`, `formateurLibreDisponible`, `laLeconModifieeNeRendPasSonFormateurIndisponible`, `disponiblesSeulementDansSonAutoEcole`, `creneauIncompletRefuse`, `disponiblesRegleSansBase`.

### RG-04 : Archivage (fait)

> L'archivage d'un élève conserve les informations nécessaires à l'historique de son dossier.

- **Principe** : archiver ne déplace aucune donnée. L'élève est marqué (`eArchivage = 1`, `eEtat = 'TERMINE'`) et tout son dossier reste en place : identité, coordonnées, NEPH, formateur référent, mot de passe, leçons. Le trigger `trg_eleve_archivage` écrit chaque archivage et chaque réactivation dans le journal `Archivage`, avec la date et le formateur référent du moment.
- **Réactivation** (« dossier exploitable pour un possible retour ») : la marque est levée, l'état redevient `EN_COURS` s'il a un formateur référent, `A_ATTRIBUER` sinon.
- **Règles** :
  - seuls les élèves actifs peuvent être archivés et seuls les archivés réactivés ;
  - Directeur seulement, et seulement dans son auto-école ;
  - un élève archivé disparaît des listes et du tableau de bord ;
  - on ne peut plus lui planifier de leçon, mais ses leçons existantes restent visibles dans le planning et la recherche ;
  - il peut toujours être supprimé définitivement.
- **Détail complet** : [docs/archivage/ARCHIVAGE.md](../archivage/ARCHIVAGE.md). Script : `v4/archivage_v4.sql`.
- **Code** : `GestionService.archiverEleve`, `desarchiverEleve`, `listerElevesArchives` ; `EleveDao.archiver`, `desarchiver`, `listerArchives`, `estArchive` ; contrôle dans `LeconService.controlerAvantEcriture`.
- **Tests** : toute la classe `ArchivageServiceTest` (18 tests), plus `GestionServiceTest.lesElevesArchivesNApparaissentPas` et `TableauDeBordServiceTest.lesElevesArchivesNeSontPasSignales`.

### RG-05 : Établissement (fait)

> Les données consultées ou modifiées sont limitées à l'auto‑école de l'utilisateur connecté.

- **Principe** : l'auto-école vient **toujours** de la `Session`, jamais d'une saisie. Chaque requête des DAO filtre dessus (`WHERE uIdAutoEcole = ?`). Pour une leçon, l'auto-école est celle de son formateur ; à l'écriture, l'élève **et** le formateur doivent appartenir à l'auto-école.
- **Code** : tous les DAO ; `GestionService`, `LeconService`, `ProfilService`.
- **Tests** :
  - `GestionServiceTest` : `listeDesElevesDeSonAutoEcoleSeulement`, `listeDesFormateursDeSonAutoEcoleSeulement`, `chargerUnUtilisateurDUneAutreAutoEcoleImpossible`, `modifierUnUtilisateurDUneAutreAutoEcoleImpossible`, `supprimerDansUneAutreAutoEcoleImpossible` ;
  - `LeconServiceTest` : `listeDesLeconsDeSonAutoEcoleSeulement`, `eleveOuFormateurDUneAutreAutoEcoleRefuse`, `modifierUneLeconDUneAutreAutoEcoleImpossible`, `supprimerUneLeconDUneAutreAutoEcoleImpossible`, `lesLeconsDUneAutreAutoEcoleNeBloquentPas`.

### RG-06 : Traçabilité (à faire)

> Les opérations portant sur des données personnelles continuent d'alimenter le mécanisme de journalisation prévu lors de la mission 2.

- **Existant** : la base `bdRgpdLog`, table `Evenement` (login, IP, type d'événement, table ciblée, date) : script `DOC-SLAM/SQL/bdRgpdLog/v0/patch_v0.sql`.
- **Constat** : ni le PHP ni l'application Java ne l'alimentent, et aucun compte MySQL n'a de droit dessus ([MIGRATION.md §5](../migration/MIGRATION.md)).

---

## 2. Règles du projet

Règles reprises de l'espace Pro ou ajoutées pendant le développement. Elles complètent celles du cahier des charges.

### RP-01 : Validité d'une leçon (fait)

- Élève, formateur, date, heure de début et durée sont obligatoires.
- La durée est un nombre **entier de minutes**, strictement positif (`Lecon.lDuree INT`).
- La leçon se termine **avant minuit** (pas de leçon sur deux jours).
- L'heure se saisit au format `HH:MM` ; une saisie invalide donne un message clair.
- Le formateur doit être un formateur (la clé étrangère refuse un directeur ou un élève).
- L'élève ne doit pas être archivé (RG-04).
- **Code** : `LeconService.valider`, `lireHeure`, `lireDuree`, `controlerAvantEcriture`.
- **Tests** (`LeconServiceTest`) : `uneLeconCompleteEstValide`, `champsObligatoires`, `laDureeDoitEtrePositive`, `laLeconDoitFinirAvantMinuit`, `lectureDeLHeure`, `lectureDeLaDuree`, `saisieInvalideRefuseeAvantLaBase`, `unDirecteurNePeutPasEtreLeFormateur`.

### RP-02 : Déplacement d'une leçon (fait)

- Déplacer une leçon = la modifier. Le contrôle des chevauchements ignore la leçon elle-même : on peut la décaler de quelques minutes sans conflit avec son ancien créneau.
- **Tests** (`LeconServiceTest`) : `uneLeconModifieeNeSeBloquePasElleMeme`, `modifierUneLecon`.

### RP-03 : Accès selon le rôle (fait)

- Trois rôles, déduits de la base dans cet ordre : **Directeur** (`uDirecteur = 1`) > **Formateur** (ligne dans `Formateur`) > **Élève** (ligne dans `Eleve`).
- La gestion des élèves et formateurs, et celle des leçons, sont **réservées au Directeur** : contrôle dans le service et bouton masqué dans `MainView`.
- **Tests** : `GestionServiceTest.reserveAuDirecteur`, `LeconServiceTest.reserveAuDirecteur`, `AuthServiceTest.leRoleEstDeduitDeLaBase`.

### RP-04 : Compte MySQL selon le rôle (CT-03) (fait)

- Pas de compte administrateur : `cpt_auth` avant connexion et pour `MotDePasse`, puis `cpt_dir`, `cpt_for` ou `cpt_ele` selon le rôle.
- **Code** : `config/Database`.
- **Tests** : toute la classe `DatabaseTest`.

### RP-05 : Authentification (fait)

- Connexion par login et mot de passe vérifié en bcrypt (hash compatible avec l'espace Pro).
- Refus sans détail (« identifiants incorrects ») si le login est inconnu, le mot de passe faux, un champ vide ou le compte sans mot de passe.
- **Code** : `AuthService.connecter`, `UtilisateurDao.trouverIdentifiants`, `PasswordUtil.verifier`.
- **Tests** (`AuthServiceTest`) : `connexionDuDirecteur`, `mauvaisMotDePasseRefuse`, `loginInconnuRefuse`, `champsVidesRefuses`, `compteSansMotDePasseRefuse`, `deconnexionFermeLaSession` ; `PasswordUtilTest.verifieUnHashProduitParPhp`, `verifieLeHashDuJeuDEssai`.

### RP-06 : Politique de mot de passe (fait)

- **Complexité** (au renouvellement) : au moins 12 caractères, une minuscule, une majuscule, un chiffre et un caractère spécial : identique à `verifUpdatePassword` du PHP.
- **Expiration** : 90 jours après `mDateRenouvellement` ; date absente = expiré.
- **Renouvellement forcé** : tant qu'il a expiré, la navigation est bloquée.
- **Stockage** : hash bcrypt `$2y$10$`, jamais le mot de passe en clair.
- **Code** : `AuthService`, `PasswordUtil`, `MainView.bloquerNavigation`.
- **Tests** : `AuthServiceTest` (`expireAuBoutDe90Jours`, `sansDateLeMotDePasseEstExpire`, `motDePasseVieuxDe100JoursExpire`, `motDePasseJamaisRenouveleExpire`, `motDePasseRenouveleAujourdhuiNonExpire`, `changerMotDePasse`, `leNouveauMotDePasseEstHacheEnBase`, `confirmationDifferenteRefusee`, `motDePasseTropSimpleRefuse`) ; `PasswordUtilTest` (`complexiteIdentiqueAuPhp`, `hacherProduitUnHash2yVerifiable`, `libelleDeForceCommeLaJaugeDuPhp`).

### RP-07 : Inscription d'un élève ou d'un formateur (fait)

- Nom, prénom, login, mot de passe et email (valide) obligatoires ; date de naissance obligatoire pour un élève.
- Rattachement automatique à l'auto-école du directeur.
- NEPH vide enregistré en `NULL` (sinon conflit d'unicité dès le 2ᵉ élève sans NEPH).
- Numéro d'autorisation du formateur préfixé par `AUTH-`.
- **Tout ou rien** : `Utilisateur` + `Eleve`/`Formateur` dans une transaction ; si l'enregistrement du mot de passe échoue ensuite, l'utilisateur est supprimé.
- **Tests** (`GestionServiceTest`) : `ajouterUnEleve`, `ajoutEleveChampsObligatoires`, `loginDejaPrisRefuseSansRienEnregistrer`, `nephEnDoubleRefuseEtTransactionAnnulee`, `plusieursElevesSansNeph`, `ajouterUnFormateurPrefixeAUTH`, `numeroAutorisationObligatoireEtUnique`.

### RP-08 : Unicité (fait)

- Login, email, NEPH et numéro d'autorisation sont uniques (contraintes de la base). Un doublon donne un message lisible au lieu d'une erreur SQL.
- **Tests** : `ValidationTest.traduireExpliqueLesDoublons`, `ProfilServiceTest.emailDejaUtiliseRefuse`, `GestionServiceTest.loginDejaPrisRefuseSansRienEnregistrer`.

### RP-09 : Suppression d'un élève ou d'un formateur (fait)

- Suppression **définitive** (`DELETE FROM Utilisateur`) ; la base supprime en cascade la fiche, le mot de passe et les leçons.
- Avant de supprimer un formateur, ses élèves sont **détachés** (`eIdFormateur = NULL`) : sans cela, la cascade effacerait leur fiche.
- Un directeur ne peut pas se supprimer lui-même.
- **Tests** (`GestionServiceTest`) : `supprimerUnEleveSupprimeTout`, `supprimerUnFormateurGardeSesEleves`, `neJamaisSeSupprimerSoiMeme`.
- Pour un élève, l'**archivage** (RG-04) est l'opération normale de fin de dossier ; la suppression définitive reste possible (par exemple pour une inscription faite par erreur). Supprimer un élève archivé efface aussi son journal d'archivage.

### RP-10 : Profil (fait)

- Chaque utilisateur, quel que soit son rôle, peut modifier son nom, son prénom et son email ; l'en-tête « Bonjour, … » est mis à jour.
- **Tests** (`ProfilServiceTest`) : toute la classe.

### RP-11 : Tableau de bord (fait)

Calculé à partir des données courantes à chaque ouverture de l'onglet et sur « Actualiser » (exigence 4). Réservé au Directeur, limité à son auto-école. Les élèves archivés (`eArchivage = 1`) ne sont pas pris en compte.

| Indicateur | Règle |
|---|---|
| Leçons du jour | Leçons dont la date est aujourd'hui, triées par heure, avec horaire, élève et formateur |
| Prochaines leçons | Les **10** premières leçons à partir de demain |
| Élèves sans formateur référent | `Eleve.eIdFormateur` vide |
| Élèves sans leçon depuis au moins 30 jours | Dernière leçon suivie (date ≤ aujourd'hui) il y a **30 jours ou plus**, ou aucune leçon suivie. Les élèves inscrits depuis moins de 30 jours ne sont pas comptés. |
| Anomalie « Chevauchement » | Deux leçons **à venir** (à partir d'aujourd'hui) du même élève ou du même formateur qui se chevauchent. L'application l'interdit (RG-01, RG-02), mais une saisie faite ailleurs (espace Pro, SQL) peut en créer. |
| Anomalie « Élève sans leçon » | Élève inscrit depuis **plus de 30 jours** qui n'a **aucune** leçon, ni passée ni prévue |

- **Code** : `TableauDeBordService` (`charger`, `sansLeconDepuis`, `inscritsSansLecon`, `chevauchements`), `EleveDao.listerSuivi`, `LeconDao.rechercher`.
- **Tests** (`TableauDeBordServiceTest`) : `derniereLeconIlYA30JoursCompte`, `derniereLeconRecenteNeComptePas`, `jamaisDeLeconCompteSeulementSiInscritDepuis30Jours`, `inscritDepuisPlusDe30JoursSansLeconEstUneAnomalie`, `inscritDepuis30JoursExactementOuAvecUneLeconNestPasUneAnomalie`, `chevauchementDuMemeFormateurDetecte`, `chevauchementDuMemeEleveDetecte`, `pasDAnomalieSansChevauchementOuEntrePersonnesDifferentes`, `reserveAuDirecteur`, `leconsDuJourDeSonAutoEcoleSeulement`, `leconsDuJourTrieesParHeure`, `prochainesLeconsAPartirDeDemain`, `prochainesLeconsLimiteesA10`, `elevesSansReferent`, `elevesSansLeconDepuis30Jours`, `anomalieChevauchementEnBase`, `lesChevauchementsPassesNeSontPasSignales`, `anomalieInscritSansLecon`, `aucuneAnomalieSurLeJeuDEssai`.

### RP-12 : Planning et recherche de leçons (fait)

- Une seule recherche sert à tout : critères **facultatifs** et cumulables : période (du, au, bornes incluses, chacune pouvant rester vide), élève, formateur. Résultat trié par date puis heure.
  - Vue Jour : du = au = le jour ; vue Semaine : du lundi au samedi ; planning d'un élève / d'un formateur : filtre correspondant ; onglet Recherche : critères saisis.
- Une période dont la fin précède le début est refusée.
- La recherche ne sort jamais de l'auto-école, même avec l'id d'un élève ou d'un formateur d'une autre auto-école.
- **Code** : `LeconService.rechercher`, `LeconDao.rechercher`.
- **Tests** (`LeconServiceTest`) : `rechercheParPeriode`, `rechercheParEleveEtFormateur`, `rechercheNeSortJamaisDeSonAutoEcole`, `periodeInverseeRefusee`, `rechercheReserveeAuDirecteur`.

---

## 3. Points à trancher

### Décidés (2026-11-17)

| # | Sujet | Décision |
|---|---|---|
| 1 | **Rôle « secrétariat »** | Un compte Secrétaire sera ajouté plus tard. En attendant, le Directeur a accès à toutes les fonctions de gestion. |
| 2 | **Archivage (RG-04)** | Première version (v3) réalisée par un autre membre de l'équipe. Choix retenu : les données restent en place et la table `Archivage` sert de journal ; corrections et réactivation dans le script v4 ([ARCHIVAGE.md](../archivage/ARCHIVAGE.md)). |
| 3 | **« État de formation »** (exigence 1) | Réalisé par un autre membre de l'équipe, comme l'archivage. |
| 4 | **Anomalies de planning** (exigence 4) | Leçons qui se chevauchent déjà en base, et élèves inscrits depuis plus de **30 jours** sans aucune leçon (RP-11). |
| 6 | **Organisation des écrans** | Toutes les fonctions dans la page **Gestion**, en onglets ; le Directeur y arrive à la connexion, sur le tableau de bord. |
| 7 | **Interfaces** | Deux IHM (classique et moderne) qui partagent les services, avec une bascule en un clic ([ARCHITECTURE.md §8](../architecture/ARCHITECTURE.md#8-deux-ihm--classique-et-moderne)). Planning en grille faite maison (pas de CalendarFX), sans modification de la table `Lecon`. |

### Encore ouverts

Questions à décider avant de développer la suite :

| # | Question | Pourquoi |
|---|---|---|
| 5 | **Journalisation RGPD (RG-06)** : quels événements, quelle IP pour une application de bureau, quel compte MySQL pour écrire dans `bdRgpdLog` ? | Rien n'existe encore, ni côté PHP ni côté Java |
