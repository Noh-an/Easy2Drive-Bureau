# Cahier des charges — Mission 3 : Easy2Drive Gestion (volet applicatif)

| Référence | Version | Date | Statut |
|---|---|---|---|
| E2D-M3-CDC | 1.0 | 01 octobre 2026 | Pour réalisation |

> Copie de travail du cahier des charges fourni. C'est **la référence du périmètre** de la mission 3.
> L'avancement exigence par exigence est suivi dans le [README](../README.md#avancement-par-rapport-au-cahier-des-charges) ; les règles de gestion et leur implémentation dans [regles-gestion/REGLES-GESTION.md](regles-gestion/REGLES-GESTION.md).

## Objet du document

Le présent cahier des charges décrit le besoin attendu pour Easy2Drive Gestion. Il fixe le périmètre, les exigences fonctionnelles et les conditions de réception de la version livrée, sans imposer l'organisation interne du développement.

## Contexte

Easy2Drive est une entreprise de 70 salariés spécialisée dans la conception, le développement et la commercialisation de supports pédagogiques imprimés et numériques pour les différentes catégories de permis de conduire. Sa plateforme Easy2Drive.fr est utilisée par environ 6 000 auto‑écoles et plus de 500 000 élèves.

L'espace « Pro » mis en place lors des missions précédentes permet déjà aux auto‑écoles de gérer une partie de leurs utilisateurs, de leurs élèves et de leurs formateurs. Easy2Drive souhaite compléter cet environnement par une application de bureau utilisée au quotidien à l'accueil ou au secrétariat.

Le présent cahier des charges porte sur Easy2Drive Gestion. La solution doit s'appuyer sur le système d'information existant et utiliser la même base de données que l'espace Pro.

Documents joints au cahier des charges : script de la base de données initiale ; caractéristiques du hachage et du salage des mots de passe.

## Objectif

L'objectif est de disposer d'un outil administratif rapide à utiliser pour consulter les dossiers, organiser les leçons et disposer d'une vue immédiate de l'activité de l'auto‑école. Les informations saisies depuis l'application doivent rester cohérentes avec celles de l'espace Pro.

## Périmètre de cette version

La version demandée couvre la gestion courante des élèves et des formateurs, le planning des leçons et un tableau de bord d'activité. Elle doit également reprendre les exigences de sécurité et de traçabilité déjà appliquées au système existant.

**Hors périmètre** : la gestion des présentations aux examens et la gestion détaillée des horaires de travail ou des absences des formateurs ne sont pas demandées dans cette version. Elles pourront faire l'objet d'une évolution ultérieure.

**Priorité** : les exigences fonctionnelles 3 et 4 sont les plus urgentes à développer. Les exigences 1 et 2 sont déjà en partie couvertes par l'espace Pro : elles sont traitées ensuite, s'il reste du temps.

## Situation existante

Les réalisations des missions 1 et 2 constituent le point de départ du projet. Elles sont réutilisées et il ne s'agit pas de reconstruire l'existant.

| Réf. | Élément | Description |
|---|---|---|
| EX-01 | Espace Pro | L'authentification, les profils utilisateurs et les fonctions déjà disponibles sur le Web restent en place. Les deux applications exploitent les mêmes données métier. |
| EX-02 | Base de données | La base actuelle est reprise. Son schéma peut être modifié ou complété pour couvrir les nouveaux besoins. Les évolutions devront être reproductibles à partir de scripts SQL versionnés. |
| EX-03 | Sécurité et journalisation | Les mécanismes mis en place lors de la mission précédente pour la protection des accès et le traçage des opérations portant sur des données personnelles restent applicables. |
| EX-04 | Outils de projet | Gitea reste le dépôt de référence pour les sources, les scripts et la documentation. |

## Utilisateurs et contraintes d'usage

L'utilisateur principal est le personnel administratif de l'auto‑école. Easy2Drive Gestion est un outil de travail courant : rechercher un élève, retrouver une leçon ou modifier un créneau ne doit pas nécessiter une succession d'écrans sans lien avec l'action en cours.

Un utilisateur ne doit accéder qu'aux informations de son établissement. Les données d'une autre auto‑école ne doivent être ni visibles ni modifiables depuis l'application.

## Exigences fonctionnelles

### 1. Gestion administrative des élèves

Le secrétariat doit pouvoir rechercher un élève et ouvrir sa fiche. Celle-ci présente les informations utiles au suivi administratif : coordonnées, formateur référent et état de formation.

- inscrire un nouvel élève ;
- modifier ses coordonnées ;
- consulter son formateur référent et son état de formation ;
- archiver son dossier, exploitable pour un possible retour de l'élève.

### 2. Gestion des formateurs

L'application donne accès aux formateurs rattachés à l'établissement, à leurs coordonnées et aux élèves dont ils assurent le suivi.

### 3. Planning des leçons

Lors de la préparation d'une leçon, le secrétariat doit pouvoir repérer les formateurs qui ne sont pas déjà occupés sur le créneau choisi.

Une leçon associe au minimum un élève, un formateur, une date, une heure de début et une durée. Depuis le planning, le secrétariat doit pouvoir créer une leçon, la modifier, la déplacer ou l'annuler.

- consulter les leçons d'une journée ;
- consulter le planning d'un élève ;
- consulter le planning d'un formateur ;
- retrouver rapidement une leçon à partir de critères adaptés.

Avant toute création ou tout déplacement, l'application contrôle le créneau sur toute sa durée. Si l'élève ou le formateur est déjà engagé sur une leçon qui se chevauche, l'enregistrement est refusé et le motif est indiqué à l'utilisateur.

**Cas d'usage de référence** : un élève appelle pour déplacer sa leçon du mercredi. La secrétaire retrouve son dossier, consulte ses prochaines leçons, choisit un nouveau créneau et sélectionne un formateur disponible. La modification n'est enregistrée qu'après contrôle du planning de l'élève et du formateur.

### 4. Tableau de bord

À l'ouverture de l'application, le secrétariat doit disposer d'une synthèse de l'activité de l'établissement. Le tableau de bord présente au minimum :

- les leçons prévues le jour même, avec leur horaire, l'élève et le formateur concernés ;
- les prochaines leçons planifiées ;
- les élèves qui n'ont pas de formateur référent ;
- les élèves qui n'ont suivi aucune leçon depuis au moins 30 jours ;
- les anomalies de planning ou dossiers nécessitant une action du secrétariat.

Les indicateurs sont calculés à partir des données courantes du système d'information et sont actualisés à l'ouverture du tableau de bord.

## Règles de gestion

| Réf. | Règle | Énoncé |
|---|---|---|
| RG-01 | Chevauchement élève | Un élève ne peut pas être affecté à deux leçons dont les horaires se chevauchent. |
| RG-02 | Chevauchement formateur | Un formateur ne peut pas être affecté à deux leçons dont les horaires se chevauchent. |
| RG-03 | Disponibilité | Pour le besoin de cette version, un formateur est considéré comme disponible lorsqu'aucune leçon qui lui est affectée ne chevauche le créneau demandé. |
| RG-04 | Archivage | L'archivage d'un élève conserve les informations nécessaires à l'historique de son dossier. |
| RG-05 | Établissement | Les données consultées ou modifiées sont limitées à l'auto‑école de l'utilisateur connecté. |
| RG-06 | Traçabilité | Les opérations portant sur des données personnelles continuent d'alimenter le mécanisme de journalisation prévu lors de la mission 2. |

## Contraintes et exigences transverses

| Réf. | Contrainte | Énoncé |
|---|---|---|
| CT-01 | Technologie | Easy2Drive Gestion est une application de bureau développée en Java. |
| CT-02 | Base existante | La solution utilise la base de données issue des missions précédentes. Les évolutions du modèle sont livrées avec les scripts permettant de les reproduire. |
| CT-03 | Accès aux données | Le fonctionnement courant de l'application ne doit pas reposer sur un compte administrateur de la base. Les droits attribués sont adaptés aux opérations nécessaires. |
| CT-04 | Configuration | Les paramètres dépendant de l'environnement, en particulier les informations de connexion, ne sont pas écrits en dur dans le code source. |
| CT-05 | Sécurité | Les mécanismes de sécurisation et de traçabilité mis en place lors de la mission 2 sont conservés ou adaptés sans régression de protection. |
| CT-06 | Déploiement | La version remise doit pouvoir être installée et configurée sur un poste de travail à partir du mode opératoire fourni. |

## Livrables attendus

Ils doivent correspondre à la version effectivement présentée en recette.

| Livrable | Contenu | Où le trouver dans le dépôt |
|---|---|---|
| Application | Version fonctionnelle et déployable | Sources + [README](../README.md) (lancement) |
| Sources | Dépôt Gitea à jour, avec le code et les fichiers utiles à la reprise | Ce dépôt |
| Base de données | Scripts SQL pour passer de la base existante à la version utilisée | [DOC-SLAM/SQL/](DOC-SLAM/SQL/) et [architecture/ARCHITECTURE.md §6](architecture/ARCHITECTURE.md#6-base-de-données) |
| Documentation technique | Installation, configuration, évolutions réalisées | [README](../README.md), [architecture/](architecture/ARCHITECTURE.md), [migration/](migration/MIGRATION.md) |
| Mode opératoire | Installation, configuration, prise en main | [README](../README.md#démarrage-rapide-mode-opératoire) |
| Recette | Scénarios de test et compte rendu des résultats | [tests/TESTS.md](tests/TESTS.md) |

## Recette et critères d'acceptation

La recette porte sur la version livrée. Les jeux de données pourront être adaptés pour vérifier des cas particuliers, notamment les conflits de planning. Une exigence est considérée comme satisfaite lorsque le comportement observé correspond au besoin décrit dans le présent document.

| Réf. | Critère | Énoncé |
|---|---|---|
| REC-01 | Création d'une leçon | Sur un créneau libre, la leçon est enregistrée et apparaît dans les vues de planning concernées. |
| REC-02 | Conflit élève | Une création ou un déplacement qui chevauche une autre leçon de l'élève est refusé avec un message compréhensible. |
| REC-03 | Conflit formateur | Une création ou un déplacement qui chevauche une autre leçon du formateur est refusé avec un message compréhensible. |
| REC-04 | Cohérence des données | Une donnée partagée avec l'espace Pro reste cohérente après modification depuis Easy2Drive Gestion. |
| REC-05 | Tableau de bord | Sur un jeu de données connu, les indicateurs et listes affichés correspondent aux données enregistrées. |
| REC-06 | Cloisonnement | Une session ouverte pour un établissement ne permet pas d'accéder aux données d'une autre auto‑école. |

## Réversibilité

Le dépôt, les scripts et la documentation remis doivent permettre à une autre équipe de reprendre le projet sans dépendre des postes de développement utilisés pendant sa réalisation.
