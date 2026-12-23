-- CREATION DES COMPTES :

CREATE USER 'directeur'@'%' IDENTIFIED BY 'Q01LH*r3GA&n';
CREATE USER 'formateur'@'%' IDENTIFIED BY '2lea*0qBB&p6';
CREATE USER 'eleve'@'%' IDENTIFIED BY '720Vo1uK*@b5';
CREATE USER 'motdepasse'@'%' IDENTIFIED BY '#Zf!gw*412SY';

-- Attribution des privilèges du compte "directeur" de la base de test

GRANT ALL PRIVILEGES 
ON testE2D.Utilisateur
TO 'directeur'@'%';

GRANT ALL PRIVILEGES 
ON testE2D.Eleve
TO 'directeur'@'%';

GRANT ALL PRIVILEGES 
ON testE2D.Formateur
TO 'directeur'@'%';

GRANT ALL PRIVILEGES 
ON testE2D.AutoEcole
TO 'directeur'@'%';

-- Attribution des privilèges du compte "formateur" de la base de test

GRANT SELECT, UPDATE
ON testE2D.Utilisateur
TO 'formateur'@'%';

GRANT SELECT, UPDATE
ON testE2D.Eleve
TO 'formateur'@'%';

GRANT SELECT, UPDATE
ON testE2D.Formateur
TO 'formateur'@'%';

GRANT SELECT
ON testE2D.AutoEcole
TO 'formateur'@'%';

-- Attribution des privilèges du compte "eleve" de la base de test

GRANT SELECT, UPDATE
ON testE2D.Utilisateur
TO 'eleve'@'%';

GRANT SELECT, UPDATE
ON testE2D.Eleve
TO 'eleve'@'%';

GRANT SELECT
ON testE2D.Formateur
TO 'eleve'@'%';

GRANT SELECT
ON testE2D.AutoEcole
TO 'eleve'@'%';

-- Attribution des privilèges du compte "motdepasse" de la base de test

GRANT SELECT, UPDATE, INSERT
ON testE2D.MotDePasse
TO 'motdepasse'@'%';


GRANT SELECT
ON testE2D.Utilisateur
TO 'motdepasse'@'%';