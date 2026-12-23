ALTER TABLE `Eleve` ADD COLUMN IF NOT EXISTS `eEtat` ENUM('A_ATTRIBUER','EN_COURS','TERMINE') NOT NULL DEFAULT 'A_ATTRIBUER';
UPDATE `Eleve` SET `eEtat` = 'TERMINE' WHERE `eEtat` = 'A_ATTRIBUER' AND `eArchivage` = 1;
UPDATE `Eleve` SET `eEtat` = 'EN_COURS' WHERE `eEtat` = 'A_ATTRIBUER' AND `eIdFormateur` IS NOT NULL;
CREATE TABLE IF NOT EXISTS `Archivage` (
  `arId` INT AUTO_INCREMENT NOT NULL,
  `arIdEleve` INT NOT NULL,
  `arIdFormateur` INT NULL DEFAULT NULL ,
  `arDate` DATETIME NOT NULL DEFAULT current_timestamp() ,
   PRIMARY KEY (`arId`)
)
ENGINE = InnoDB;

ALTER TABLE `Archivage` ADD COLUMN IF NOT EXISTS `arAction` ENUM('ARCHIVAGE','REACTIVATION') NOT NULL DEFAULT 'ARCHIVAGE' AFTER `arIdFormateur`;
ALTER TABLE `Archivage` DROP FOREIGN KEY IF EXISTS `fk_archi_eleve`;
ALTER TABLE `Archivage` DROP FOREIGN KEY IF EXISTS `fk_archi_formateur`;
ALTER TABLE `Archivage` ADD CONSTRAINT `fk_archi_eleve` FOREIGN KEY (`arIdEleve`) REFERENCES `Eleve` (`eIdUtilisateur`) ON DELETE CASCADE ON UPDATE RESTRICT;
ALTER TABLE `Archivage` ADD CONSTRAINT `fk_archi_formateur` FOREIGN KEY (`arIdFormateur`) REFERENCES `Formateur` (`fIdUtilisateur`) ON DELETE SET NULL ON UPDATE RESTRICT;
DROP TRIGGER IF EXISTS `trg_eleve_etat`;
DROP TRIGGER IF EXISTS `trg_eleve_archivage`;

DELIMITER //
CREATE TRIGGER trg_eleve_archivage
AFTER UPDATE ON Eleve
FOR EACH ROW
BEGIN
    IF NEW.eArchivage = 1 AND NOT (OLD.eArchivage <=> 1) THEN
        INSERT INTO Archivage (arIdEleve, arIdFormateur, arAction, arDate)
        VALUES (NEW.eIdUtilisateur, NEW.eIdFormateur, 'ARCHIVAGE', NOW());
    ELSEIF OLD.eArchivage = 1 AND NOT (NEW.eArchivage <=> 1) THEN
        INSERT INTO Archivage (arIdEleve, arIdFormateur, arAction, arDate)
        VALUES (NEW.eIdUtilisateur, NEW.eIdFormateur, 'REACTIVATION', NOW());
    END IF;
END//
DELIMITER ;
GRANT SELECT ON devdb.Archivage TO 'cpt_dir'@'%';
