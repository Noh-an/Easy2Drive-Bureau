-- Création compte dédié :
CREATE USER IF NOT EXISTS 'admin_easydrive'@'%' IDENTIFIED BY 'aq0S^4WJsc';
GRANT ALL PRIVILEGES ON devdb.* TO 'admin_easydrive'@'%';

-- Création des comptes :
CREATE USER IF NOT EXISTS 'cpt_secr'@'%' IDENTIFIED BY 'SwO0EpPl#ppK';
CREATE USER IF NOT EXISTS 'cpt_dir'@'%' IDENTIFIED BY 'R2diVYa9cOBM0Q';
CREATE USER IF NOT EXISTS 'cpt_for'@'%' IDENTIFIED BY 'za2Ku6h7dOh9z4';
CREATE USER IF NOT EXISTS 'cpt_ele'@'%' IDENTIFIED BY 'ChangerCeMotDePasse123!';
CREATE USER IF NOT EXISTS 'cpt_auth'@'%' IDENTIFIED BY 'Xo6vQIN6EnktCE';

-- Attribution des privilèges du compte "secretaire" de la base de test
GRANT ALL PRIVILEGES ON devdb.Utilisateur TO 'cpt_secr'@'%';
GRANT ALL PRIVILEGES ON devdb.Eleve TO 'cpt_secr'@'%';
GRANT ALL PRIVILEGES ON devdb.Formateur TO 'cpt_secr'@'%';
GRANT ALL PRIVILEGES ON devdb.AutoEcole TO 'cpt_secr'@'%';
GRANT ALL PRIVILEGES ON devdb.Lecon TO 'cpt_secr'@'%';
GRANT ALL PRIVILEGES ON devdb.Archivage TO 'cpt_secr'@'%';

-- Attribution des privilèges du compte "directeur" de la base de test
GRANT ALL PRIVILEGES ON devdb.Utilisateur TO 'cpt_dir'@'%';
GRANT ALL PRIVILEGES ON devdb.Eleve TO 'cpt_dir'@'%';
GRANT ALL PRIVILEGES ON devdb.Formateur TO 'cpt_dir'@'%';
GRANT ALL PRIVILEGES ON devdb.AutoEcole TO 'cpt_dir'@'%';
GRANT ALL PRIVILEGES ON devdb.Lecon TO 'cpt_dir'@'%';
GRANT ALL PRIVILEGES ON devdb.Archivage TO 'cpt_dir'@'%';

-- Attribution des privilèges du compte "formateur" de la base de test
GRANT SELECT, UPDATE ON devdb.Utilisateur TO 'cpt_for'@'%';
GRANT SELECT, UPDATE ON devdb.Eleve TO 'cpt_for'@'%';
GRANT SELECT, UPDATE ON devdb.Formateur TO 'cpt_for'@'%';
GRANT SELECT ON devdb.AutoEcole TO 'cpt_for'@'%';
GRANT SELECT ON devdb.Lecon TO 'cpt_for'@'%';

-- Attribution des privilèges du compte "eleve" de la base de test
GRANT SELECT, UPDATE ON devdb.Utilisateur TO 'cpt_ele'@'%';
GRANT SELECT, UPDATE ON devdb.Eleve TO 'cpt_ele'@'%';
GRANT SELECT ON devdb.Formateur TO 'cpt_ele'@'%';
GRANT SELECT ON devdb.AutoEcole TO 'cpt_ele'@'%';
GRANT SELECT, INSERT, UPDATE ON devdb.Lecon TO 'cpt_ele'@'%';

-- Attribution des privilèges du compte "motdepasse" de la base de test
GRANT SELECT, UPDATE, INSERT ON devdb.MotDePasse TO 'cpt_auth'@'%';
GRANT SELECT ON devdb.Utilisateur TO 'cpt_auth'@'%';
GRANT SELECT ON devdb.Eleve TO 'cpt_auth'@'%';
GRANT SELECT ON devdb.Formateur TO 'cpt_auth'@'%';
GRANT SELECT ON devdb.AutoEcole TO 'cpt_auth'@'%';

FLUSH PRIVILEGES;