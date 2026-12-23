CREATE TABLE `Lecon` ( 
  `lId` INT AUTO_INCREMENT NOT NULL,
  `lIdEleve` INT NOT NULL,
  `lIdFormateur` INT NOT NULL,
  `lDate` DATE NOT NULL,
  `lHeureDebut` TIME NOT NULL,
  `lDuree` INT NOT NULL,
   PRIMARY KEY (`lId`)
)
ENGINE = InnoDB;
CREATE TABLE `Formateur` ( 
  `fIdUtilisateur` INT NOT NULL,
  `fNumeroAutorisation` VARCHAR(50) NOT NULL,
   PRIMARY KEY (`fIdUtilisateur`),
  CONSTRAINT `numeroAutorisation` UNIQUE (`fNumeroAutorisation`)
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
  `eArchivage` TINYINT NULL DEFAULT 0 ,
  `eEtat` ENUM('A_ATTRIBUER','EN_COURS','TERMINE') NOT NULL DEFAULT 'A_ATTRIBUER' ,
   PRIMARY KEY (`eIdUtilisateur`),
  CONSTRAINT `NEPH` UNIQUE (`eNEPH`)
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
  CONSTRAINT `login` UNIQUE (`uLogin`),
  CONSTRAINT `email` UNIQUE (`uEmail`)
)
ENGINE = InnoDB;
CREATE TABLE `AutoEcole` ( 
  `aId` INT AUTO_INCREMENT NOT NULL,
  `aRaisonSociale` VARCHAR(255) NOT NULL,
  `aRue` VARCHAR(255) NOT NULL,
  `aCodePostal` VARCHAR(10) NOT NULL,
  `aVille` VARCHAR(100) NOT NULL,
   PRIMARY KEY (`aId`)
)
ENGINE = InnoDB;
CREATE TABLE `Archivage` ( 
  `arId` INT AUTO_INCREMENT NOT NULL,
  `arIdEleve` INT NOT NULL,
  `arIdFormateur` INT NULL DEFAULT NULL,
  `arDate` DATETIME NOT NULL DEFAULT current_timestamp() ,
   PRIMARY KEY (`arId`)
)
ENGINE = InnoDB;
CREATE TABLE `MotDePasse` ( 
  `mIdUtilisateur` INT NOT NULL,
  `mMdp` VARCHAR(255) NULL DEFAULT NULL ,
  `mDateRenouvellement` DATE NULL DEFAULT NULL 
)
ENGINE = InnoDB;
ALTER TABLE `Lecon` ADD CONSTRAINT `fk_lecon_formateur` FOREIGN KEY (`lIdFormateur`) REFERENCES `Formateur` (`fIdUtilisateur`) ON DELETE CASCADE ON UPDATE RESTRICT;
ALTER TABLE `Lecon` ADD CONSTRAINT `fk_lecon_eleve` FOREIGN KEY (`lIdEleve`) REFERENCES `Eleve` (`eIdUtilisateur`) ON DELETE CASCADE ON UPDATE RESTRICT;
ALTER TABLE `Formateur` ADD CONSTRAINT `Formateur_ibfk_1` FOREIGN KEY (`fIdUtilisateur`) REFERENCES `Utilisateur` (`uId`) ON DELETE CASCADE ON UPDATE RESTRICT;
ALTER TABLE `Eleve` ADD CONSTRAINT `fk_formateur_eleve` FOREIGN KEY (`eIdFormateur`) REFERENCES `Formateur` (`fIdUtilisateur`) ON DELETE CASCADE ON UPDATE RESTRICT;
ALTER TABLE `Eleve` ADD CONSTRAINT `Eleve_ibfk_1` FOREIGN KEY (`eIdUtilisateur`) REFERENCES `Utilisateur` (`uId`) ON DELETE CASCADE ON UPDATE RESTRICT;
ALTER TABLE `Utilisateur` ADD CONSTRAINT `Utilisateur_ibfk_1` FOREIGN KEY (`uIdAutoEcole`) REFERENCES `AutoEcole` (`aId`) ON DELETE CASCADE ON UPDATE RESTRICT;
ALTER TABLE `Archivage` ADD CONSTRAINT `fk_archi_formateur` FOREIGN KEY (`arIdFormateur`) REFERENCES `Formateur` (`fIdUtilisateur`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `Archivage` ADD CONSTRAINT `fk_archi_eleve` FOREIGN KEY (`arIdEleve`) REFERENCES `Eleve` (`eIdUtilisateur`) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE `MotDePasse` ADD CONSTRAINT `MotDePasse_ibfk_1` FOREIGN KEY (`mIdUtilisateur`) REFERENCES `Utilisateur` (`uId`) ON DELETE CASCADE ON UPDATE RESTRICT;
