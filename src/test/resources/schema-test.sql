-- Schéma de test : devdb v0 (docs/DOC-SLAM/SQL/devdb/v0/export_v0.sql) + table Lecon et Eleve.eArchivage (v2).
-- Mêmes colonnes, contraintes UNIQUE et ON DELETE CASCADE que la base réelle.

CREATE USER IF NOT EXISTS cpt_dir PASSWORD 'test' ADMIN;
CREATE USER IF NOT EXISTS cpt_for PASSWORD 'test' ADMIN;
CREATE USER IF NOT EXISTS cpt_ele PASSWORD 'test' ADMIN;

CREATE TABLE AutoEcole (
  aId INT AUTO_INCREMENT NOT NULL,
  aRaisonSociale VARCHAR(255) NOT NULL,
  aRue VARCHAR(255) NOT NULL,
  aCodePostal VARCHAR(10) NOT NULL,
  aVille VARCHAR(100) NOT NULL,
  PRIMARY KEY (aId)
);

CREATE TABLE Utilisateur (
  uId INT AUTO_INCREMENT NOT NULL,
  uLogin VARCHAR(50) NOT NULL,
  uNom VARCHAR(100) NOT NULL,
  uPrenom VARCHAR(100) NOT NULL,
  uEmail VARCHAR(255) NOT NULL,
  uIdAutoEcole INT NOT NULL,
  uDirecteur TINYINT NULL DEFAULT 0,
  PRIMARY KEY (uId),
  CONSTRAINT email UNIQUE (uEmail),
  CONSTRAINT login UNIQUE (uLogin)
);

CREATE TABLE Formateur (
  fIdUtilisateur INT NOT NULL,
  fNumeroAutorisation VARCHAR(50) NOT NULL,
  PRIMARY KEY (fIdUtilisateur),
  CONSTRAINT numeroAutorisation UNIQUE (fNumeroAutorisation)
);

CREATE TABLE Eleve (
  eIdUtilisateur INT NOT NULL,
  eDateNaissance DATE NOT NULL,
  eRue VARCHAR(255) NOT NULL,
  eCodePostal VARCHAR(10) NOT NULL,
  eVille VARCHAR(100) NOT NULL,
  eDateInscription DATE NULL DEFAULT CURRENT_DATE,
  eNEPH VARCHAR(20) NULL DEFAULT NULL,
  eIdFormateur INT NULL DEFAULT NULL,
  eArchivage BOOLEAN DEFAULT 0,       -- v2 (update_devdb_v2.sql) ; colonne 8, voir TriggerArchivageH2
  eEtat ENUM('A_ATTRIBUER','EN_COURS','TERMINE') NOT NULL DEFAULT 'A_ATTRIBUER',   -- v4
  PRIMARY KEY (eIdUtilisateur),
  CONSTRAINT NEPH UNIQUE (eNEPH)
);

-- Journal des archivages et réactivations (v4/archivage_v4.sql)
CREATE TABLE Archivage (
  arId INT AUTO_INCREMENT NOT NULL,
  arIdEleve INT NOT NULL,
  arIdFormateur INT NULL DEFAULT NULL,
  arAction ENUM('ARCHIVAGE','REACTIVATION') NOT NULL DEFAULT 'ARCHIVAGE',
  arDate TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (arId)
);

CREATE TABLE MotDePasse (
  mIdUtilisateur INT NOT NULL,
  mMdp VARCHAR(255) NULL DEFAULT NULL,
  mDateRenouvellement DATE NULL DEFAULT NULL
);

CREATE TABLE Lecon (
  lId INT AUTO_INCREMENT PRIMARY KEY,
  lIdEleve INT NOT NULL,
  lIdFormateur INT NOT NULL,
  lDate DATE NOT NULL,
  lHeureDebut TIME NOT NULL,
  lDuree INT NOT NULL
);

ALTER TABLE Utilisateur ADD CONSTRAINT Utilisateur_ibfk_1 FOREIGN KEY (uIdAutoEcole) REFERENCES AutoEcole (aId) ON DELETE CASCADE;
ALTER TABLE Eleve ADD CONSTRAINT Eleve_ibfk_1 FOREIGN KEY (eIdUtilisateur) REFERENCES Utilisateur (uId) ON DELETE CASCADE;
ALTER TABLE Eleve ADD CONSTRAINT fk_formateur_eleve FOREIGN KEY (eIdFormateur) REFERENCES Formateur (fIdUtilisateur) ON DELETE CASCADE;
ALTER TABLE Formateur ADD CONSTRAINT Formateur_ibfk_1 FOREIGN KEY (fIdUtilisateur) REFERENCES Utilisateur (uId) ON DELETE CASCADE;
ALTER TABLE MotDePasse ADD CONSTRAINT MotDePasse_ibfk_1 FOREIGN KEY (mIdUtilisateur) REFERENCES Utilisateur (uId) ON DELETE CASCADE;
ALTER TABLE Lecon ADD CONSTRAINT fk_lecon_eleve FOREIGN KEY (lIdEleve) REFERENCES Eleve (eIdUtilisateur) ON DELETE CASCADE;
ALTER TABLE Lecon ADD CONSTRAINT fk_lecon_formateur FOREIGN KEY (lIdFormateur) REFERENCES Formateur (fIdUtilisateur) ON DELETE CASCADE;
ALTER TABLE Archivage ADD CONSTRAINT fk_archi_eleve FOREIGN KEY (arIdEleve) REFERENCES Eleve (eIdUtilisateur) ON DELETE CASCADE;
ALTER TABLE Archivage ADD CONSTRAINT fk_archi_formateur FOREIGN KEY (arIdFormateur) REFERENCES Formateur (fIdUtilisateur) ON DELETE SET NULL;

-- Trigger d'archivage : en H2, une classe Java (même règle que trg_eleve_archivage en MySQL)
CREATE TRIGGER trg_eleve_archivage AFTER UPDATE ON Eleve FOR EACH ROW CALL 'fr.easy2drive.gestion.TriggerArchivageH2';

-- Jeu d'essai : deux auto-écoles, chacune avec un directeur, un formateur et un élève.
INSERT INTO AutoEcole (aId, aRaisonSociale, aRue, aCodePostal, aVille) VALUES
  (1, 'Auto-école Dijon', '1 rue A', '21000', 'Dijon'),
  (2, 'Auto-école Beaune', '2 rue B', '21200', 'Beaune');

INSERT INTO Utilisateur (uId, uLogin, uNom, uPrenom, uEmail, uIdAutoEcole, uDirecteur) VALUES
  (1, 'dir1', 'Martin', 'Alice', 'alice@dijon.fr', 1, 1),
  (2, 'for1', 'Bernard', 'Bruno', 'bruno@dijon.fr', 1, 0),
  (3, 'ele1', 'Petit', 'Chloé', 'chloe@dijon.fr', 1, 0),
  (4, 'dir2', 'Durand', 'David', 'david@beaune.fr', 2, 1),
  (5, 'for2', 'Leroy', 'Emma', 'emma@beaune.fr', 2, 0),
  (6, 'ele2', 'Moreau', 'Félix', 'felix@beaune.fr', 2, 0);

INSERT INTO Formateur (fIdUtilisateur, fNumeroAutorisation) VALUES (2, 'AUTH-111'), (5, 'AUTH-555');

INSERT INTO Eleve (eIdUtilisateur, eDateNaissance, eRue, eCodePostal, eVille, eNEPH, eIdFormateur, eEtat) VALUES
  (3, '2005-04-12', '3 rue C', '21000', 'Dijon', 'NEPH-3', 2, 'EN_COURS'),
  (6, '2006-09-30', '6 rue F', '21200', 'Beaune', 'NEPH-6', 5, 'EN_COURS');

ALTER TABLE Utilisateur ALTER COLUMN uId RESTART WITH 100;
ALTER TABLE Lecon ALTER COLUMN lId RESTART WITH 100;

-- Une leçon par auto-école (le 20/11/2026 à 9h00, 60 min).
INSERT INTO Lecon (lId, lIdEleve, lIdFormateur, lDate, lHeureDebut, lDuree) VALUES
  (1, 3, 2, '2026-11-20', '09:00:00', 60),
  (2, 6, 5, '2026-11-20', '09:00:00', 60);
