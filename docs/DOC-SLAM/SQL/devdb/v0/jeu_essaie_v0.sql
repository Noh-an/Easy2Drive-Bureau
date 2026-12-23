-- =============================================================
--  JEU D'ESSAI - Easy2Drive
--  Convention login : Prenom.InitialeNom  (ex: Jean.A)
--  Mot de passe unique pour tous : Test1234!
--  Hash bcrypt (PASSWORD_DEFAULT) de "Test1234!" :
--  $2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2
--
--  Répartition des uId :
--    1  - 5  → Directeurs        (5)
--    6  - 15 → Formateurs actifs (10, 2 par auto-école, 3 élèves chacun)
--    16 - 17 → Formateurs sans élèves (2, en plus)
--    18 - 47 → Élèves            (30, 3 par formateur actif)
-- =============================================================

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE MotDePasse;
TRUNCATE TABLE Eleve;
TRUNCATE TABLE Formateur;
TRUNCATE TABLE Utilisateur;
TRUNCATE TABLE AutoEcole;
SET FOREIGN_KEY_CHECKS = 1;

-- =============================================================
-- 1. AUTO-ÉCOLES (5)
-- =============================================================
INSERT INTO AutoEcole (aId, aRaisonSociale, aRue, aCodePostal, aVille)
VALUES
(1, 'Auto-école du Centre',   '12 rue de la Paix',         '21000', 'Dijon'),
(2, "Auto-école de l'Est",   '5 avenue Jean Jaurès',      '21000', 'Dijon'),
(3, 'Auto-école du Nord',     '8 boulevard Carnot',        '21000', 'Dijon'),
(4, 'Auto-école du Sud',      '15 place de la République', '21000', 'Dijon'),
(5, "Auto-école de l'Ouest", '23 rue de la Liberté',      '21000', 'Dijon');


-- =============================================================
-- 2. DIRECTEURS (1 par auto-école = 5) — uId 1 à 5
-- =============================================================
INSERT INTO Utilisateur (uId, uLogin, uNom, uPrenom, uEmail, uIdAutoEcole, uDirecteur)
VALUES
(1, 'Sophie.M',   'Martin',   'Sophie',   'sophie.martin@easy2drive.fr',   1, 1),
(2, 'Pierre.D',   'Dubois',   'Pierre',   'pierre.dubois@easy2drive.fr',   2, 1),
(3, 'Marie.L',    'Leroy',    'Marie',    'marie.leroy@easy2drive.fr',     3, 1),
(4, 'Antoine.M',  'Moreau',   'Antoine',  'antoine.moreau@easy2drive.fr',  4, 1),
(5, 'Isabelle.G', 'Girard',   'Isabelle', 'isabelle.girard@easy2drive.fr', 5, 1);


-- =============================================================
-- 3. FORMATEURS ACTIFS (2 par auto-école = 10) — uId 6 à 15
-- =============================================================
INSERT INTO Utilisateur (uId, uLogin, uNom, uPrenom, uEmail, uIdAutoEcole, uDirecteur)
VALUES
-- Auto-école 1 (Centre)
(6,  'Lucas.D',   'Dupont',   'Lucas',   'lucas.dupont@easy2drive.fr',   1, 0),
(7,  'Camille.B', 'Bernard',  'Camille', 'camille.bernard@easy2drive.fr',1, 0),
-- Auto-école 2 (Est)
(8,  'Hugo.T',    'Thomas',   'Hugo',    'hugo.thomas@easy2drive.fr',    2, 0),
(9,  'Emma.R',    'Richard',  'Emma',    'emma.richard@easy2drive.fr',   2, 0),
-- Auto-école 3 (Nord)
(10, 'Nathan.P',  'Petit',    'Nathan',  'nathan.petit@easy2drive.fr',   3, 0),
(11, 'Lea.R',     'Robert',   'Léa',     'lea.robert@easy2drive.fr',     3, 0),
-- Auto-école 4 (Sud)
(12, 'Maxime.S',  'Simon',    'Maxime',  'maxime.simon@easy2drive.fr',   4, 0),
(13, 'Julie.M',   'Michel',   'Julie',   'julie.michel@easy2drive.fr',   4, 0),
-- Auto-école 5 (Ouest)
(14, 'Theo.L',    'Lefebvre', 'Théo',    'theo.lefebvre@easy2drive.fr',  5, 0),
(15, 'Chloe.L',   'Lefevre',  'Chloé',   'chloe.lefevre@easy2drive.fr',  5, 0);

-- =============================================================
-- 4. FORMATEURS SANS ÉLÈVES (2 supplémentaires) — uId 16 à 17
-- =============================================================
INSERT INTO Utilisateur (uId, uLogin, uNom, uPrenom, uEmail, uIdAutoEcole, uDirecteur)
VALUES
(16, 'Alexis.F',  'Fontaine', 'Alexis',  'alexis.fontaine@easy2drive.fr', 1, 0),
(17, 'Sarah.C',   'Colin',    'Sarah',   'sarah.colin@easy2drive.fr',     3, 0);

-- Assignation de tous les formateurs (actifs + sans élèves)
INSERT INTO Formateur (fIdUtilisateur, fNumeroAutorisation)
VALUES
(6,  'AUTH-100001'),
(7,  'AUTH-100002'),
(8,  'AUTH-100003'),
(9,  'AUTH-100004'),
(10, 'AUTH-100005'),
(11, 'AUTH-100006'),
(12, 'AUTH-100007'),
(13, 'AUTH-100008'),
(14, 'AUTH-100009'),
(15, 'AUTH-100010'),
(16, 'AUTH-100011'), -- sans élèves
(17, 'AUTH-100012'); -- sans élèves


-- =============================================================
-- 5. ÉLÈVES (3 par formateur actif = 30) — uId 18 à 47
-- =============================================================
INSERT INTO Utilisateur (uId, uLogin, uNom, uPrenom, uEmail, uIdAutoEcole, uDirecteur)
VALUES
-- Élèves formateur 6 - Lucas.D (Centre)
(18, 'Tom.G',       'Garcia',    'Tom',       'tom.garcia@mail.fr',        1, 0),
(19, 'Ines.M',      'Martinez',  'Inès',      'ines.martinez@mail.fr',     1, 0),
(20, 'Axel.R',      'Rodriguez', 'Axel',      'axel.rodriguez@mail.fr',    1, 0),
-- Élèves formateur 7 - Camille.B (Centre)
(21, 'Manon.L',     'Lopez',     'Manon',     'manon.lopez@mail.fr',       1, 0),
(22, 'Raphael.G',   'Gonzalez',  'Raphaël',   'raphael.gonzalez@mail.fr',  1, 0),
(23, 'Oceane.P',    'Perez',     'Océane',    'oceane.perez@mail.fr',      1, 0),
-- Élèves formateur 8 - Hugo.T (Est)
(24, 'Theo.W',      'Wilson',    'Théo',      'theo.wilson@mail.fr',       2, 0),
(25, 'Jade.M',      'Moore',     'Jade',      'jade.moore@mail.fr',        2, 0),
(26, 'Enzo.T',      'Taylor',    'Enzo',      'enzo.taylor@mail.fr',       2, 0),
-- Élèves formateur 9 - Emma.R (Est)
(27, 'Lola.A',      'Anderson',  'Lola',      'lola.anderson@mail.fr',     2, 0),
(28, 'Mathis.J',    'Jackson',   'Mathis',    'mathis.jackson@mail.fr',    2, 0),
(29, 'Camille.W',   'White',     'Camille',   'camille.white@mail.fr',     2, 0),
-- Élèves formateur 10 - Nathan.P (Nord)
(30, 'Louis.H',     'Harris',    'Louis',     'louis.harris@mail.fr',      3, 0),
(31, 'Zoe.M',       'Martine',   'Zoé',       'zoe.martine@mail.fr',       3, 0),
(32, 'Ethan.T',     'Thompson',  'Ethan',     'ethan.thompson@mail.fr',    3, 0),
-- Élèves formateur 11 - Lea.R (Nord)
(33, 'Lucie.G',     'Garcon',    'Lucie',     'lucie.garcon@mail.fr',      3, 0),
(34, 'Alexis.M',    'Marteau',   'Alexis',    'alexis.marteau@mail.fr',    3, 0),
(35, 'Elisa.R',     'Robin',     'Elisa',     'elisa.robin@mail.fr',       3, 0),
-- Élèves formateur 12 - Maxime.S (Sud)
(36, 'Victor.B',    'Blanc',     'Victor',    'victor.blanc@mail.fr',      4, 0),
(37, 'Anais.N',     'Noir',      'Anaïs',     'anais.noir@mail.fr',        4, 0),
(38, 'Tristan.R',   'Rouge',     'Tristan',   'tristan.rouge@mail.fr',     4, 0),
-- Élèves formateur 13 - Julie.M (Sud)
(39, 'Charlotte.B', 'Bleu',      'Charlotte', 'charlotte.bleu@mail.fr',    4, 0),
(40, 'Nicolas.V',   'Vert',      'Nicolas',   'nicolas.vert@mail.fr',      4, 0),
(41, 'Eva.J',       'Jaune',     'Eva',       'eva.jaune@mail.fr',         4, 0),
-- Élèves formateur 14 - Theo.L (Ouest)
(42, 'Romain.D',    'Durand',    'Romain',    'romain.durand@mail.fr',     5, 0),
(43, 'Clara.F',     'Faure',     'Clara',     'clara.faure@mail.fr',       5, 0),
(44, 'Jules.P',     'Perrin',    'Jules',     'jules.perrin@mail.fr',      5, 0),
-- Élèves formateur 15 - Chloe.L (Ouest)
(45, 'Nina.B',      'Bonnet',    'Nina',      'nina.bonnet@mail.fr',       5, 0),
(46, 'Hugo.M',      'Mercier',   'Hugo',      'hugo.mercier@mail.fr',      5, 0),
(47, 'Alice.L',     'Laurent',   'Alice',     'alice.laurent@mail.fr',     5, 0);

-- Assignation en tant qu'élèves
INSERT INTO Eleve (eIdUtilisateur, eDateNaissance, eRue, eCodePostal, eVille, eDateInscription, eIdFormateur)
VALUES
-- Formateur 6
(18, '2005-03-12', '1 rue des Acacias',      '21000', 'Dijon', '2026-01-10', 6),
(19, '2004-07-22', '3 avenue Garibaldi',     '21000', 'Dijon', '2026-01-15', 6),
(20, '2006-11-05', '7 rue Pasteur',          '21000', 'Dijon', '2026-02-01', 6),
-- Formateur 7
(21, '2003-09-18', '14 rue du Bois',         '21000', 'Dijon', '2026-01-20', 7),
(22, '2005-12-30', '22 rue Victor Hugo',     '21000', 'Dijon', '2026-02-10', 7),
(23, '2004-04-14', '9 impasse des Lilas',    '21000', 'Dijon', '2026-02-20', 7),
-- Formateur 8
(24, '2006-01-08', '5 rue Molière',          '21000', 'Dijon', '2026-01-05', 8),
(25, '2003-06-19', '31 avenue de la Gare',   '21000', 'Dijon', '2026-01-25', 8),
(26, '2005-08-27', '17 rue des Roses',       '21000', 'Dijon', '2026-03-01', 8),
-- Formateur 9
(27, '2004-02-11', '6 rue du Moulin',        '21000', 'Dijon', '2026-02-05', 9),
(28, '2006-10-03', '28 boulevard Voltaire',  '21000', 'Dijon', '2026-02-15', 9),
(29, '2003-05-25', '11 rue Lafayette',       '21000', 'Dijon', '2026-03-10', 9),
-- Formateur 10
(30, '2005-07-16', '19 rue Diderot',         '21000', 'Dijon', '2026-01-12', 10),
(31, '2004-03-29', '4 rue Jean Macé',        '21000', 'Dijon', '2026-01-28', 10),
(32, '2006-09-07', '36 rue de Verdun',       '21000', 'Dijon', '2026-02-18', 10),
-- Formateur 11
(33, '2003-11-20', '8 rue des Fleurs',       '21000', 'Dijon', '2026-02-22', 11),
(34, '2005-01-14', '13 rue Championnet',     '21000', 'Dijon', '2026-03-05', 11),
(35, '2004-08-09', '25 rue Gambetta',        '21000', 'Dijon', '2026-03-15', 11),
-- Formateur 12
(36, '2006-04-03', '10 rue du Château',      '21000', 'Dijon', '2026-01-08', 12),
(37, '2003-12-17', '42 rue de Bourgogne',    '21000', 'Dijon', '2026-01-22', 12),
(38, '2005-06-28', '7 rue des Vignes',       '21000', 'Dijon', '2026-02-12', 12),
-- Formateur 13
(39, '2004-10-11', '16 rue Monge',           '21000', 'Dijon', '2026-02-25', 13),
(40, '2006-02-23', '33 avenue Foch',         '21000', 'Dijon', '2026-03-08', 13),
(41, '2003-08-15', '2 rue des Pins',         '21000', 'Dijon', '2026-03-20', 13),
-- Formateur 14
(42, '2005-05-19', '18 rue Berlioz',         '21000', 'Dijon', '2026-01-14', 14),
(43, '2004-11-07', '27 rue de la Fontaine',  '21000', 'Dijon', '2026-02-03', 14),
(44, '2006-07-31', '5 rue des Alouettes',    '21000', 'Dijon', '2026-02-28', 14),
-- Formateur 15
(45, '2003-04-22', '39 rue Buffon',          '21000', 'Dijon', '2026-01-17', 15),
(46, '2005-09-14', '12 rue des Capucines',   '21000', 'Dijon', '2026-02-07', 15),
(47, '2004-06-03', '8 allée des Marronniers','21000', 'Dijon', '2026-03-12', 15);


-- =============================================================
-- 6. MOTS DE PASSE — tous les utilisateurs (uId 1 à 47)
--    Mot de passe en clair : Test1234!
-- =============================================================
INSERT INTO MotDePasse (mIdUtilisateur, mMdp)
VALUES
(1,  '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(2,  '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(3,  '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(4,  '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(5,  '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(6,  '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(7,  '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(8,  '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(9,  '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(10, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(11, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(12, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(13, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(14, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(15, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(16, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(17, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(18, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(19, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(20, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(21, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(22, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(23, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(24, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(25, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(26, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(27, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(28, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(29, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(30, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(31, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(32, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(33, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(34, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(35, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(36, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(37, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(38, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(39, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(40, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(41, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(42, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(43, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(44, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(45, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(46, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2'),
(47, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2');