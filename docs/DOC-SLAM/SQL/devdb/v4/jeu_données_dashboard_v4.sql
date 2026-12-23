DELETE FROM `Lecon` WHERE `lIdEleve` BETWEEN 18 AND 23 OR `lIdFormateur` IN (6, 7, 16);
DELETE FROM `Utilisateur` WHERE `uId` IN (48, 49, 50);

INSERT INTO `Utilisateur`
    (`uId`, `uLogin`, `uNom`, `uPrenom`, `uEmail`, `uIdAutoEcole`, `uDirecteur`)
VALUES
    (48, 'Noah.B', 'Benoit', 'Noah', 'noah.benoit@mail.fr', 1, 0),
    (49, 'Lina.K', 'Kaya', 'Lina', 'lina.kaya@mail.fr', 1, 0),
    (50, 'Adam.F', 'Fabre', 'Adam', 'adam.fabre@mail.fr', 1, 0);

INSERT INTO `Eleve`
    (`eIdUtilisateur`, `eDateNaissance`, `eRue`, `eCodePostal`, `eVille`, `eDateInscription`, `eIdFormateur`, `eEtat`)
VALUES
    (48, '2007-02-14', '4 rue Monge', '21000', 'Dijon', '2026-08-20', NULL, 'A_ATTRIBUER'),
    (49, '2008-06-03', '11 rue Chabot-Charny', '21000', 'Dijon', '2026-11-10', NULL, 'A_ATTRIBUER'),
    (50, '2006-09-21', '2 place Darcy', '21000', 'Dijon', '2026-03-02', 7, 'EN_COURS');

INSERT INTO `MotDePasse`
    (`mIdUtilisateur`, `mMdp`, `mDateRenouvellement`)
VALUES
    (48, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL),
    (49, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL),
    (50, '$2y$10$LuROAe.rUBG98nhY8tKTguYLEBXrJWiTogcau69uohSzaOE3N12c2', NULL);

UPDATE `Eleve` SET `eArchivage` = 1, `eEtat` = 'TERMINE' WHERE `eIdUtilisateur` = 50;

INSERT INTO `Lecon`
    (`lIdEleve`, `lIdFormateur`, `lDate`, `lHeureDebut`, `lDuree`)
VALUES
    (19, 6, '2026-10-01', '10:00:00', 60),
    (18, 6, '2026-11-19', '08:00:00', 90),
    (21, 7, '2026-11-19', '09:00:00', 120),
    (20, 6, '2026-11-19', '10:00:00', 60),
    (23, 7, '2026-11-19', '11:30:00', 60),
    (22, 7, '2026-11-19', '14:00:00', 60),
    (18, 16, '2026-11-19', '16:00:00', 60),
    (20, 6, '2026-11-20', '08:30:00', 60),
    (23, 7, '2026-11-20', '10:00:00', 60),
    (22, 7, '2026-11-20', '10:30:00', 60),
    (18, 6, '2026-11-20', '14:00:00', 90),
    (18, 6, '2026-11-21', '09:00:00', 60),
    (18, 16, '2026-11-21', '09:30:00', 60),
    (21, 7, '2026-11-21', '11:00:00', 60),
    (20, 6, '2026-11-23', '09:00:00', 120),
    (23, 7, '2026-11-23', '14:00:00', 60),
    (21, 7, '2026-11-24', '10:00:00', 60),
    (22, 16, '2026-11-24', '15:00:00', 90),
    (18, 6, '2026-11-25', '08:00:00', 60),
    (19, 6, '2026-11-26', '10:00:00', 60),
    (20, 6, '2026-11-26', '14:00:00', 60);
