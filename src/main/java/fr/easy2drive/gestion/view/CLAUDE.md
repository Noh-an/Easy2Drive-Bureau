# CLAUDE.md : mise en place de l'IHM et du visuel d'Easy2Drive Gestion

Ce prompt porte sur la **mise en place de l'IHM et du visuel** : deux interfaces interchangeables et la direction artistique des maquettes. Il s'applique à toute création ou modification d'écran.

Il complète `docs/CLAUDE.md` (règles générales du projet) et `src/test/CLAUDE.md` (tests). Le résultat attendu est décrit dans `docs/ihm/IHM.md`.

---

## Contexte

Easy2Drive Gestion est une application de bureau JavaFX pour le secrétariat des auto-écoles. Elle travaille sur la base MySQL `devdb`, partagée avec l'espace Pro PHP.

- Java 21, Maven (`mvnw`), JavaFX 21 avec des vues **écrites en Java, sans FXML**.
- Couches : `view/` → `service/` → `dao/` → MySQL. Les vues n'écrivent **jamais** de SQL et ne contiennent **aucune** règle métier : elles appellent les services et affichent le résultat ou le message de `ServiceException`.
- **Les fonctionnalités existent déjà** et sont testées : connexion et profil (`AuthService`, `ProfilService`), élèves et formateurs (`GestionService`), leçons, planning, recherche et formateurs disponibles (`LeconService`), tableau de bord (`TableauDeBordService`). Le travail porte **uniquement sur l'affichage**.
- **Le schéma de la base ne change pas.**
- Maquettes de référence : vue Semaine et vue Jour d'un emploi du temps, menu latéral à gauche, logo easy2drive. Les maquettes montrent des cours scolaires : **reprendre la direction artistique, pas le contenu**. Une leçon = élève, formateur, date, heure de début, durée.

## Objectif

1. **Deux IHM interchangeables** qui appellent les mêmes services :
   - **classique** (`view/classique/`) : les écrans d'origine, en composants JavaFX standard, sans feuille de style ;
   - **moderne** (`view/moderne/`) : les maquettes, thème AtlantaFX.

   Un bouton dans chaque IHM fait passer à l'autre **sans déconnecter** l'utilisateur. Le choix est mémorisé sur le poste.
2. Une **page Gestion** (Directeur) qui regroupe les fonctions existantes en onglets : Tableau de bord, Planning, Recherche, Élèves, Formateurs. Le Directeur y arrive à la connexion, sur le tableau de bord.
3. Le **visuel** de l'IHM moderne d'après les maquettes : menu latéral, cartes, planning en grille, couleurs, police, icônes, logo.

## Stack de l'IHM moderne

- **AtlantaFX** (`io.github.mkpaz:atlantafx-base`, thème `PrimerLight`) comme base.
- **Ikonli** (`ikonli-javafx` + `ikonli-feather-pack`) pour les icônes.
- Police **Inter** embarquée dans `src/main/resources/fonts/` (TTF statiques Regular, Medium, SemiBold, Bold + licence OFL), chargée au démarrage de l'IHM.
- **Pas de CalendarFX** : grille de planning faite maison, pour coller aux maquettes et obliger toute modification à passer par le service.
- Versions exactes et figées dans le `pom.xml`.

## Architecture imposée

- `view/Ihm.java` : contrat d'une IHM (`code()`, `libelleBascule()`, `largeur()`, `hauteur()`, `appliquerTheme(Scene)`, `ecranConnexion(App)`, `ecranPrincipal(App)`).
- `App` garde l'IHM courante :
  - `basculerIhm()` change d'IHM, enregistre le choix (`java.util.prefs.Preferences`, clé `ihm`) et réaffiche l'écran de connexion ou l'écran principal selon que la `Session` est ouverte ;
  - l'IHM moderne est utilisée par défaut.
- `IhmClassique.appliquerTheme` : Modena, aucune feuille de style. `IhmModerne.appliquerTheme` : polices, `PrimerLight`, `css/easy2drive.css`.
- `Alertes` applique la feuille de style de l'IHM courante à ses boîtes de dialogue.
- `view/Formats.java` : dates, heures et durées en français, communes aux deux IHM.
- Déplacer les vues existantes avec `git mv` pour garder leur historique.

## Direction artistique (IHM moderne)

- **Toutes les couleurs dans `src/main/resources/css/easy2drive.css`, sous forme de variables dans `.root`. Aucune couleur dans le Java** (ni `Color`, ni `#…`, ni `setStyle` avec une couleur) : le Java ajoute uniquement des classes CSS.
  - principale `#9293e7` (boutons, leçon sélectionnée, jour actuel) ;
  - fond `#f0f2fd` ;
  - texte `#1c1d4a`, texte secondaire `#5f6180` ;
  - accent foncé `#3d3ea3` (élément actif, ligne de l'heure actuelle) ;
  - variante claire `#dcdcf8`, bordures `#e2e4f6` ;
  - danger `#a3263a`.
- Rediriger les variables d'AtlantaFX (`-color-accent-emphasis`, `-color-fg-default`, `-color-border-default`…) vers cette palette, pour que les composants standard suivent la charte.
- Police Inter ; coins arrondis de 10 à 16 px ; **zones cliquables d'au moins 44 px** ; texte foncé sur les boutons de couleur principale (contraste).
- Une couleur par formateur dans le planning (6 styles `.formateur-N`), attribuée selon le rang du formateur dans l'auto-école pour que deux formateurs ne partagent pas une couleur.
- Logo : le fichier SVG fourni, reconstruit en formes JavaFX. Ses couleurs passent par des classes CSS, pas par les attributs du fichier.
- Composants : menu latéral (logo, entrées avec icône, entrée active surlignée, bascule et déconnexion en bas, carte de l'utilisateur), cartes blanches arrondies, sélecteurs en pastilles, navigation « ‹ Aujourd'hui › », en-tête de page (titre, sous-titre, actions à droite).

## Écrans attendus (IHM moderne)

Chaque écran s'appuie sur les services existants.

| Écran | Contenu |
|---|---|
| Connexion | Carte centrée : logo, login, mot de passe, erreur, « Se connecter », lien vers l'IHM classique |
| Cadre | Menu latéral (Accueil, Gestion si Directeur, Mon profil, bascule, Déconnexion) ; navigation bloquée tant que le mot de passe a expiré |
| Gestion | Titre, auto-école, pastilles des onglets ; un double clic sur une leçon ouvre sa vue Jour ; « Voir le planning » filtre le planning sur la personne |
| Tableau de bord | 4 indicateurs, 5 listes, « Actualiser » |
| Planning, Semaine | Lundi–samedi, 7h–20h ; jour actuel et ligne de l'heure actuelle ; leçons simultanées côte à côte ; infobulle par bloc ; clic sur une leçon = vue Jour ; clic sur un créneau libre = saisie à cette heure ; filtres élève / formateur |
| Planning, Jour | Grille du jour, mini-calendrier du mois (jours avec leçons, jour choisi), fiche de la leçon avec Modifier / Supprimer |
| Saisie d'une leçon | Fenêtre modale : élève, jour, début, durée, formateur parmi les seuls disponibles (liste recalculée à chaque changement) ; en cas de refus du service, motif affiché et fenêtre gardée ouverte |
| Recherche | Élève, formateur, du, au ; tableau des résultats ; ouverture dans le planning |
| Élèves, Formateurs | Recherche par nom, inscription, modification, suppression avec confirmation, « Voir le planning » |
| Profil | Mes informations ; mot de passe avec jauge de force ; mode « expiré » |

Dans l'IHM classique, les mêmes fonctions sont proposées en version simple (tableaux), dans une page Gestion à onglets.

**Aucun bouton factice** : un bouton présent fonctionne. Pas de vue Mois ni de glisser-déposer sans demande.

---

## Méthode de travail : normes à respecter

### 1. Avant d'écrire du code : explorer, proposer, attendre

1. **Explore le projet** : structure, conventions, services et vues existants, `docs/`. Ne suppose rien que le code ne confirme pas.
2. **Signale les écarts** entre la demande et le projet réel. Par exemple : du FXML demandé alors que le projet n'en utilise pas, une donnée affichée par la maquette qui n'existe pas en base.
3. **Pose les questions qui changent le résultat**, avec des options et une recommandation. Exemples : bibliothèque de calendrier, organisation des menus, contenu de l'IHM classique.
4. **Propose un plan court, en étapes numérotées**, puis **attends la validation explicite de l'utilisateur**. Une réponse à une question n'est pas une validation du plan : demande « Je lance l'étape 1 ? ».

### 2. Pendant le travail : une étape à la fois

Ordre des étapes :
1. socle IHM et bascule ;
2. thème moderne, logo et menu ;
3. page Gestion et écrans du tableau de bord ;
4. planning Semaine ;
5. fenêtre de saisie ;
6. vue Jour ;
7. recherche ;
8. élèves, formateurs et profil.

Pour **chaque étape** :

1. Construis les vues **des deux IHM** à partir des services existants. Si un écran a besoin d'une donnée que les services ne fournissent pas, signale-le et demande avant d'ajouter quoi que ce soit.
2. **Compile et lance `mvnw test`** : tous les tests doivent passer.
3. **Vérifie le rendu** de chaque écran modifié à 1360 × 860, avec des données de test : rien de tronqué, d'illisible, de mal aligné ou hors de la fenêtre.
4. **Mets à jour la documentation** concernée : `docs/ihm/IHM.md` et le README.
5. **Résume** à l'utilisateur ce qui a changé, ce qui a été vérifié, ce qui ne l'a pas été et pourquoi, et les choix faits seul.
6. **Attends sa validation avant l'étape suivante**, sauf s'il a explicitement autorisé à enchaîner. Même dans ce cas, arrête-toi et demande dès qu'un point non prévu au plan se présente.

### 3. Toujours

- **Demande avant de trancher** tout point ambigu, et note la décision dans `docs/regles-gestion/REGLES-GESTION.md` §3.
- **Ne modifie pas le code sans rapport avec l'IHM sans demander.**
- **Ne modifie pas la base.**
- **Ne commite pas et ne pousse pas sans demande.** Propose un découpage en commits si le changement est gros.
- Rapporte les résultats fidèlement : un test rouge ou un écran non vérifié se signale.
- Pas d'emojis ni de symboles décoratifs dans la documentation ; l'état s'écrit en toutes lettres.

---

## Définition de « terminé »

- `mvnw test` passe et `mvnw javafx:run` ouvre l'application dans l'IHM mémorisée.
- Chaque fonction existante est accessible dans les deux IHM et appelle le même service.
- La bascule fonctionne depuis l'écran de connexion et une fois connecté, sans déconnexion.
- `grep` ne trouve aucune couleur dans `view/` (`#[0-9a-fA-F]{6}`, `Color.`, `setStyle`).
- Chaque écran est lisible à 1360 × 860.
- `docs/ihm/IHM.md` décrit chaque écran, et le journal des modifications est à jour.
- Les scénarios de recette manuelle de l'IHM sont listés dans `docs/tests/TESTS.md`.
