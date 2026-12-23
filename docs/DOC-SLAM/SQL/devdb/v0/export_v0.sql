ALTER TABLE `Utilisateur` DROP FOREIGN KEY `Utilisateur_ibfk_1`;
ALTER TABLE `Eleve` DROP FOREIGN KEY `fk_formateur_eleve`;
ALTER TABLE `Eleve` DROP FOREIGN KEY `Eleve_ibfk_1`;
ALTER TABLE `Formateur` DROP FOREIGN KEY `Formateur_ibfk_1`;
ALTER TABLE `MotDePasse` DROP FOREIGN KEY `MotDePasse_ibfk_1`;
DROP TABLE `AutoEcole`;
DROP TABLE `Eleve`;
DROP TABLE `Formateur`;
DROP TABLE `MotDePasse`;
DROP TABLE `Utilisateur`;
CREATE TABLE `AutoEcole` ( 
  `aId` INT AUTO_INCREMENT NOT NULL,
  `aRaisonSociale` VARCHAR(255) NOT NULL,
  `aRue` VARCHAR(255) NOT NULL,
  `aCodePostal` VARCHAR(10) NOT NULL,
  `aVille` VARCHAR(100) NOT NULL,
   PRIMARY KEY (`aId`)
)
ENGINE = InnoDB;
CREATE TABLE `Eleve` ( 
  `eIdUtilisateur` INT NOT NULL,
  `eDateNaissance` DATE NOT NULL,
  `eRue` VARCHAR(255) NOT NULL,
  `eCodePostal` VARCHAR(10) NOT NULL,
  `eVille` VARCHAR(100) NOT NULL,
  `eDateInscription` DATE NULL DEFAULT current_timestamp() ,
  `eNEPH` VARCHAR(20) NULL DEFAULT NULL ,
  `eIdFormateur` INT NULL DEFAULT NULL ,
   PRIMARY KEY (`eIdUtilisateur`),
  CONSTRAINT `NEPH` UNIQUE (`eNEPH`)
)
ENGINE = InnoDB;
CREATE TABLE `Formateur` ( 
  `fIdUtilisateur` INT NOT NULL,
  `fNumeroAutorisation` VARCHAR(50) NOT NULL,
   PRIMARY KEY (`fIdUtilisateur`),
  CONSTRAINT `numeroAutorisation` UNIQUE (`fNumeroAutorisation`)
)
ENGINE = InnoDB;
CREATE TABLE `MotDePasse` ( 
  `mIdUtilisateur` INT NOT NULL,
  `mMdp` VARCHAR(255) NULL DEFAULT NULL ,
  `mDateRenouvellement` DATE NULL DEFAULT NULL 
)
ENGINE = InnoDB;
CREATE TABLE `Utilisateur` ( 
  `uId` INT AUTO_INCREMENT NOT NULL,
  `uLogin` VARCHAR(50) NOT NULL,
  `uNom` VARCHAR(100) NOT NULL,
  `uPrenom` VARCHAR(100) NOT NULL,
  `uEmail` VARCHAR(255) NOT NULL,
  `uIdAutoEcole` INT NOT NULL,
  `uDirecteur` TINYINT NULL DEFAULT 0 ,
   PRIMARY KEY (`uId`),
  CONSTRAINT `email` UNIQUE (`uEmail`),
  CONSTRAINT `login` UNIQUE (`uLogin`)
)
ENGINE = InnoDB;
TRUNCATE TABLE `AutoEcole`;
TRUNCATE TABLE `Eleve`;
TRUNCATE TABLE `Formateur`;
TRUNCATE TABLE `MotDePasse`;
TRUNCATE TABLE `Utilisateur`;
SET FOREIGN_KEY_CHECKS = 0;
INSERT INTO `AutoEcole` (`aId`, `aRaisonSociale`, `aRue`, `aCodePostal`, `aVille`) VALUES (1, 'Auto-école du Centre', '12 rue de la Paix', '21000', 'Dijon');
INSERT INTO `AutoEcole` (`aId`, `aRaisonSociale`, `aRue`, `aCodePostal`, `aVille`) VALUES (2, 'Auto-école de l\'Est', '5 avenue Jean Jaurès', '21000', 'Dijon');
INSERT INTO `AutoEcole` (`aId`, `aRaisonSociale`, `aRue`, `aCodePostal`, `aVille`) VALUES (3, 'Auto-école du Nord', '8 boulevard Carnot', '21000', 'Dijon');
INSERT INTO `AutoEcole` (`aId`, `aRaisonSociale`, `aRue`, `aCodePostal`, `aVille`) VALUES (4, 'Auto-école du Sud', '15 place de la République', '21000', 'Dijon');
INSERT INTO `AutoEcole` (`aId`, `aRaisonSociale`, `aRue`, `aCodePostal`, `aVille`) VALUES (5, 'Auto-école de l\'Ouest', '23 rue de la Liberté', '21000', 'Dijon');
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (18, '2005-03-12', '1 rue des Acacias', '21000', 'Dijon', '2026-01-10', NULL, 6);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (19, '2004-07-22', '3 avenue Garibaldi', '21000', 'Dijon', '2026-01-15', NULL, 6);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (20, '2006-11-05', '7 rue Pasteur', '21000', 'Dijon', '2026-02-01', NULL, 6);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (21, '2003-09-18', '14 rue du Bois', '21000', 'Dijon', '2026-01-20', NULL, 7);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (22, '2005-12-30', '22 rue Victor Hugo', '21000', 'Dijon', '2026-02-10', NULL, 7);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (23, '2004-04-14', '9 impasse des Lilas', '21000', 'Dijon', '2026-02-20', NULL, 7);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (24, '2006-01-08', '5 rue Molière', '21000', 'Dijon', '2026-01-05', NULL, 8);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (25, '2003-06-19', '31 avenue de la Gare', '21000', 'Dijon', '2026-01-25', NULL, 8);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (26, '2005-08-27', '17 rue des Roses', '21000', 'Dijon', '2026-03-01', NULL, 8);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (27, '2004-02-11', '6 rue du Moulin', '21000', 'Dijon', '2026-02-05', NULL, 9);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (28, '2006-10-03', '28 boulevard Voltaire', '21000', 'Dijon', '2026-02-15', NULL, 9);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (29, '2003-05-25', '11 rue Lafayette', '21000', 'Dijon', '2026-03-10', NULL, 9);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (30, '2005-07-16', '19 rue Diderot', '21000', 'Dijon', '2026-01-12', NULL, 10);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (31, '2004-03-29', '4 rue Jean Macé', '21000', 'Dijon', '2026-01-28', NULL, 10);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (32, '2006-09-07', '36 rue de Verdun', '21000', 'Dijon', '2026-02-18', NULL, 10);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (33, '2003-11-20', '8 rue des Fleurs', '21000', 'Dijon', '2026-02-22', NULL, 11);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (34, '2005-01-14', '13 rue Championnet', '21000', 'Dijon', '2026-03-05', NULL, 11);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (35, '2004-08-09', '25 rue Gambetta', '21000', 'Dijon', '2026-03-15', NULL, 11);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (36, '2006-04-03', '10 rue du Château', '21000', 'Dijon', '2026-01-08', NULL, 12);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (37, '2003-12-17', '42 rue de Bourgogne', '21000', 'Dijon', '2026-01-22', NULL, 12);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (38, '2005-06-28', '7 rue des Vignes', '21000', 'Dijon', '2026-02-12', NULL, 12);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (39, '2004-10-11', '16 rue Monge', '21000', 'Dijon', '2026-02-25', NULL, 13);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (40, '2006-02-23', '33 avenue Foch', '21000', 'Dijon', '2026-03-08', NULL, 13);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (41, '2003-08-15', '2 rue des Pins', '21000', 'Dijon', '2026-03-20', NULL, 13);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (42, '2005-05-19', '18 rue Berlioz', '21000', 'Dijon', '2026-01-14', NULL, 14);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (43, '2004-11-07', '27 rue de la Fontaine', '21000', 'Dijon', '2026-02-03', NULL, 14);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (44, '2006-07-31', '5 rue des Alouettes', '21000', 'Dijon', '2026-02-28', NULL, 14);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (45, '2003-04-22', '39 rue Buffon', '21000', 'Dijon', '2026-01-17', NULL, 15);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (46, '2005-09-14', '12 rue des Capucines', '21000', 'Dijon', '2026-02-07', NULL, 15);
INSERT INTO `Eleve` (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eNEPH`, `eIdFormateur`) VALUES (47, '2004-06-03', '8 allée des Marronniers', '21000', 'Dijon', '2026-03-12', NULL, 15);
INSERT INTO `Formateur` (`fIdUtilisateur`, `fNumeroAutorisation`) VALUES (6, 'AUTH-100001');
INSERT INTO `Formateur` (`fIdUtilisateur`, `fNumeroAutorisation`) VALUES (7, 'AUTH-100002');
INSERT INTO `Formateur` (`fIdUtilisateur`, `fNumeroAutorisation`) VALUES (8, 'AUTH-100003');
INSERT INTO `Formateur` (`fIdUtilisateur`, `fNumeroAutorisation`) VALUES (9, 'AUTH-100004');
INSERT INTO `Formateur` (`fIdUtilisateur`, `fNumeroAutorisation`) VALUES (10, 'AUTH-100005');
INSERT INTO `Formateur` (`fIdUtilisateur`, `fNumeroAutorisation`) VALUES (11, 'AUTH-100006');
INSERT INTO `Formateur` (`fIdUtilisateur`, `fNumeroAutorisation`) VALUES (12, 'AUTH-100007');
INSERT INTO `Formateur` (`fIdUtilisateur`, `fNumeroAutorisation`) VALUES (13, 'AUTH-100008');
INSERT INTO `Formateur` (`fIdUtilisateur`, `fNumeroAutorisation`) VALUES (14, 'AUTH-100009');
INSERT INTO `Formateur` (`fIdUtilisateur`, `fNumeroAutorisation`) VALUES (15, 'AUTH-100010');
INSERT INTO `Formateur` (`fIdUtilisateur`, `fNumeroAutorisation`) VALUES (16, 'AUTH-100011');
INSERT INTO `Formateur` (`fIdUtilisateur`, `fNumeroAutorisation`) VALUES (17, 'AUTH-100012');
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (1, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (2, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (3, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (4, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (5, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (6, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (7, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (8, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (9, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (10, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (11, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (12, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (13, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (14, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (15, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (16, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (17, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (18, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (19, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (20, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (21, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (22, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (23, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (24, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (25, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (26, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (27, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (28, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (29, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (30, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (31, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (32, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (33, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (34, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (35, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (36, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (37, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (38, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (39, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (40, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (41, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (42, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (43, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (44, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (45, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (46, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `MotDePasse` (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`) VALUES (47, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (1, 'Sophie.M', 'Martin', 'Sophie', 'sophie.martin@easy2drive.fr', 1, 1);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (2, 'Pierre.D', 'Dubois', 'Pierre', 'pierre.dubois@easy2drive.fr', 2, 1);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (3, 'Marie.L', 'Leroy', 'Marie', 'marie.leroy@easy2drive.fr', 3, 1);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (4, 'Antoine.M', 'Moreau', 'Antoine', 'antoine.moreau@easy2drive.fr', 4, 1);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (5, 'Isabelle.G', 'Girard', 'Isabelle', 'isabelle.girard@easy2drive.fr', 5, 1);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (6, 'Lucas.D', 'Dupont', 'Lucas', 'lucas.dupont@easy2drive.fr', 1, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (7, 'Camille.B', 'Bernard', 'Camille', 'camille.bernard@easy2drive.fr', 1, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (8, 'Hugo.T', 'Thomas', 'Hugo', 'hugo.thomas@easy2drive.fr', 2, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (9, 'Emma.R', 'Richard', 'Emma', 'emma.richard@easy2drive.fr', 2, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (10, 'Nathan.P', 'Petit', 'Nathan', 'nathan.petit@easy2drive.fr', 3, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (11, 'Lea.R', 'Robert', 'Léa', 'lea.robert@easy2drive.fr', 3, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (12, 'Maxime.S', 'Simon', 'Maxime', 'maxime.simon@easy2drive.fr', 4, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (13, 'Julie.M', 'Michel', 'Julie', 'julie.michel@easy2drive.fr', 4, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (14, 'Theo.L', 'Lefebvre', 'Théo', 'theo.lefebvre@easy2drive.fr', 5, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (15, 'Chloe.L', 'Lefevre', 'Chloé', 'chloe.lefevre@easy2drive.fr', 5, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (16, 'Alexis.F', 'Fontaine', 'Alexis', 'alexis.fontaine@easy2drive.fr', 1, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (17, 'Sarah.C', 'Colin', 'Sarah', 'sarah.colin@easy2drive.fr', 3, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (18, 'Tom.G', 'Garcia', 'Tom', 'tom.garcia@mail.fr', 1, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (19, 'Ines.M', 'Martinez', 'Inès', 'ines.martinez@mail.fr', 1, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (20, 'Axel.R', 'Rodriguez', 'Axel', 'axel.rodriguez@mail.fr', 1, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (21, 'Manon.L', 'Lopez', 'Manon', 'manon.lopez@mail.fr', 1, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (22, 'Raphael.G', 'Gonzalez', 'Raphaël', 'raphael.gonzalez@mail.fr', 1, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (23, 'Oceane.P', 'Perez', 'Océane', 'oceane.perez@mail.fr', 1, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (24, 'Theo.W', 'Wilson', 'Théo', 'theo.wilson@mail.fr', 2, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (25, 'Jade.M', 'Moore', 'Jade', 'jade.moore@mail.fr', 2, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (26, 'Enzo.T', 'Taylor', 'Enzo', 'enzo.taylor@mail.fr', 2, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (27, 'Lola.A', 'Anderson', 'Lola', 'lola.anderson@mail.fr', 2, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (28, 'Mathis.J', 'Jackson', 'Mathis', 'mathis.jackson@mail.fr', 2, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (29, 'Camille.W', 'White', 'Camille', 'camille.white@mail.fr', 2, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (30, 'Louis.H', 'Harris', 'Louis', 'louis.harris@mail.fr', 3, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (31, 'Zoe.M', 'Martine', 'Zoé', 'zoe.martine@mail.fr', 3, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (32, 'Ethan.T', 'Thompson', 'Ethan', 'ethan.thompson@mail.fr', 3, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (33, 'Lucie.G', 'Garcon', 'Lucie', 'lucie.garcon@mail.fr', 3, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (34, 'Alexis.M', 'Marteau', 'Alexis', 'alexis.marteau@mail.fr', 3, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (35, 'Elisa.R', 'Robin', 'Elisa', 'elisa.robin@mail.fr', 3, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (36, 'Victor.B', 'Blanc', 'Victor', 'victor.blanc@mail.fr', 4, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (37, 'Anais.N', 'Noir', 'Anaïs', 'anais.noir@mail.fr', 4, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (38, 'Tristan.R', 'Rouge', 'Tristan', 'tristan.rouge@mail.fr', 4, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (39, 'Charlotte.B', 'Bleu', 'Charlotte', 'charlotte.bleu@mail.fr', 4, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (40, 'Nicolas.V', 'Vert', 'Nicolas', 'nicolas.vert@mail.fr', 4, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (41, 'Eva.J', 'Jaune', 'Eva', 'eva.jaune@mail.fr', 4, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (42, 'Romain.D', 'Durand', 'Romain', 'romain.durand@mail.fr', 5, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (43, 'Clara.F', 'Faure', 'Clara', 'clara.faure@mail.fr', 5, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (44, 'Jules.P', 'Perrin', 'Jules', 'jules.perrin@mail.fr', 5, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (45, 'Nina.B', 'Bonnet', 'Nina', 'nina.bonnet@mail.fr', 5, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (46, 'Hugo.M', 'Mercier', 'Hugo', 'hugo.mercier@mail.fr', 5, 0);
INSERT INTO `Utilisateur` (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`) VALUES (47, 'Alice.L', 'Laurent', 'Alice', 'alice.laurent@mail.fr', 5, 0);
SET FOREIGN_KEY_CHECKS = 1;
ALTER TABLE `Eleve` ADD CONSTRAINT `Eleve_ibfk_1` FOREIGN KEY (`eIdUtilisateur`) REFERENCES `Utilisateur` (`uId`) ON DELETE CASCADE ON UPDATE RESTRICT;
ALTER TABLE `Eleve` ADD CONSTRAINT `fk_formateur_eleve` FOREIGN KEY (`eIdFormateur`) REFERENCES `Formateur` (`fIdUtilisateur`) ON DELETE CASCADE ON UPDATE RESTRICT;
ALTER TABLE `Formateur` ADD CONSTRAINT `Formateur_ibfk_1` FOREIGN KEY (`fIdUtilisateur`) REFERENCES `Utilisateur` (`uId`) ON DELETE CASCADE ON UPDATE RESTRICT;
ALTER TABLE `MotDePasse` ADD CONSTRAINT `MotDePasse_ibfk_1` FOREIGN KEY (`mIdUtilisateur`) REFERENCES `Utilisateur` (`uId`) ON DELETE CASCADE ON UPDATE RESTRICT;
ALTER TABLE `Utilisateur` ADD CONSTRAINT `Utilisateur_ibfk_1` FOREIGN KEY (`uIdAutoEcole`) REFERENCES `AutoEcole` (`aId`) ON DELETE CASCADE ON UPDATE RESTRICT;
