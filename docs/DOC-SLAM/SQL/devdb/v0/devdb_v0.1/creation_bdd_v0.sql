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