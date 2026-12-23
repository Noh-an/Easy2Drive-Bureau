------------ VERSION V2 de la base de données devdb --------------------------------

-- Ajout de colonne eArchivage ---------------------
ALTER TABLE Eleve 
ADD eArchivage BOOLEAN DEFAULT 0;

-- Ajout table Lecon
CREATE TABLE Lecon (
lId INT AUTO_INCREMENT PRIMARY KEY,
lIdEleve INT NOT NULL,
lIdFormateur INT NOT NULL,
lDate DATE NOT NULL,
lHeureDebut TIME NOT NULL,
lDuree INT NOT NULL,

CONSTRAINT `fk_lecon_eleve` 
FOREIGN KEY (`lIdEleve`) REFERENCES `Eleve` (`eIdUtilisateur`) 
ON DELETE CASCADE 
ON UPDATE RESTRICT,

CONSTRAINT `fk_lecon_formateur` 
FOREIGN KEY (`lIdFormateur`) REFERENCES `Formateur` (`fIdUtilisateur`) 
ON DELETE CASCADE 
ON UPDATE RESTRICT
);