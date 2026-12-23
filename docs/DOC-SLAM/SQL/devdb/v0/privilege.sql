
-- NE PAS OUBLIER DE MODIF LES IP

-- Création des comptes :

CREATE USER 'cpt_dir'@'%' IDENTIFIED BY 'Q01LH*r3GA&n';
CREATE USER 'cpt_for'@'%' IDENTIFIED BY '2lea*0qBB&p6';
CREATE USER 'cpt_ele'@'%' IDENTIFIED BY '720Vo1uK*@b5';
CREATE USER 'cpt_auth'@'%' IDENTIFIED BY '#Zf!gw*412SY';

-- Attribution des privilèges du compte "directeur" de la base de test

GRANT ALL PRIVILEGES 
ON devdb.Utilisateur
TO 'cpt_dir'@'%';

GRANT ALL PRIVILEGES 
ON devdb.Eleve
TO 'cpt_dir'@'%';

GRANT ALL PRIVILEGES 
ON devdb.Formateur
TO 'cpt_dir'@'%';

GRANT ALL PRIVILEGES 
ON devdb.AutoEcole
TO 'cpt_dir'@'%';

-- Attribution des privilèges du compte "formateur" de la base de test

GRANT SELECT, UPDATE
ON devdb.Utilisateur
TO 'cpt_for'@'%';

GRANT SELECT, UPDATE
ON devdb.Eleve
TO 'cpt_for'@'%';

GRANT SELECT, UPDATE
ON devdb.Formateur
TO 'cpt_for'@'%';

GRANT SELECT
ON devdb.AutoEcole
TO 'cpt_for'@'%';

-- Attribution des privilèges du compte "eleve" de la base de test

GRANT SELECT, UPDATE
ON devdb.Utilisateur
TO 'cpt_ele'@'%';

GRANT SELECT, UPDATE
ON devdb.Eleve
TO 'cpt_ele'@'%';

GRANT SELECT
ON devdb.Formateur
TO 'cpt_ele'@'%';

GRANT SELECT
ON devdb.AutoEcole
TO 'cpt_ele'@'%';

-- Attribution des privilèges du compte "motdepasse" de la base de test

GRANT SELECT, UPDATE, INSERT
ON devdb.MotDePasse
TO 'cpt_auth'@'%';

GRANT SELECT
ON devdb.Utilisateur
TO 'cpt_auth'@'%';

GRANT SELECT
ON devdb.Eleve
TO 'cpt_auth'@'%';

GRANT SELECT
ON devdb.Formateur
TO 'cpt_auth'@'%';

GRANT SELECT
ON devdb.AutoEcole
TO 'cpt_auth'@'%';