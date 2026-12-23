DELIMITER //
CREATE TRIGGER trg_eleve_etat
AFTER UPDATE ON Eleve
FOR EACH ROW
BEGIN
    IF NEW.eEtat = 'TERMINE' AND NOT (OLD.eEtat <=> 'TERMINE') THEN
        INSERT INTO Archivage (arIdEleve, arIdFormateur, arDate)
        VALUES (NEW.eIdUtilisateur, NULL, NOW());
    END IF;
END//
DELIMITER ;