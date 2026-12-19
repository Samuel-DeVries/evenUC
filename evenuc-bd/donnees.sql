INSERT INTO utilisateur (nom, courriel, mot_de_passe, role)
VALUES
('Anne-Marie Labelle', 'alabelle@collegeuniversel.ca', '$2b$10$q.Aqpr.b.3JDPeqRCEqHmeoMPLH4ojIzP3oOcAkwFo2kujkFks/5O', 'ORGANISATEUR'),
('Guillaume Vermette', 'gvermette@collegeuniversel.ca', '$2b$10$m8e35BYkgx9gx2NG8Dnt/OMaZnuFX8qmK041uXVcgQD7xO.cbeGyS', 'ORGANISATEUR'),
('Samuel DeVries', '2430986@collegeuniversel.ca', '$2b$10$GzFkYUjRfP8kz72K7r5doelSUIWGwH63mYjt.oDPkoSBjnqX.UvLC', 'ETUDIANT'),
('Jayden Agbovi-Alcine', '2432111@collegeuniversel.ca', '$2b$10$e4AkWXOfBAwXF8kTjGDjFe3cPwkgucHOL17MEu64Dz1XfnJqPFt.2', 'ETUDIANT'),
('Charle-Olivier Ccôté', '2432430@collegeuniversel.ca', '$2b$10$ZD63H48l.lpcdqf0f8Lbj.AkKQxMzAfbvPztxVjIioB5ZBUdsov1G', 'ETUDIANT'),
('Franck Dognon', '2431425@collegeuniversel.ca', '$2b$10$5fXjhnrlM3EvHTsht6F34.4lghMAoEHjgldWFpd0I8dN2Q/V6TupO', 'ETUDIANT');

INSERT INTO categorie (nom)
VALUES
('conférences'),
('ateliers'),
('tournois'),
('sorties'),
('soirées');

INSERT INTO evenement (titre, description, lieu, date_debut, date_fin, capacite, statut, organisateur_id, categorie_id)
VALUES
('La Ronde', 'Venez passer la journée à La Ronde à faire des manèges.', 'La Ronde, Montréal', '2026-05-18 08:00', '2026-05-18 20:00', 60, 'TERMINE', 1, 4),
('Journée interculturelle', 'Venez passer votre diner à déguster des plats de divers cultures.', 'Cafétéria du Collège', '2027-02-25 12:00', '2027-02-25 14:00', 10, 'PUBLIE', 1, 2),
('Bal de fin de session', 'Venez faire le party avec vos collegues de classe.', 'Restaurant du coin', '2026-12-12 19:30', '2026-12-13 03:00', 100, 'PUBLIE', 1, 5),
('Tournois de soccer', 'Venez compétissionner avec vos amis pour le titre de champion de soccer du Collège.', 'Gym du Collège', '2027-01-31 10:00', '2027-01-31 19:00', 60, 'PUBLIE', 2, 3),
('Décoration de citrouilles', 'Venez décorer une citrouilles et courrez la chance de gagner une carte cadeau à la cafétéria.', 'Cafétéria du Collège', '2027-10-31 13:00', '2027-10-31 15:00', 90, 'PUBLIE', 1, 2),
('Conférence de gestion de budget', 'Venez en apprendre sur la seine gestion de votre budget avec les étudiants de Technique en finences.', 'Anfithéâtre du Collège', '2027-03-29 17:00', '2027-03-29 18:30', 100, 'PUBLIE', 1, 1),
('Hackathon', 'Venez mettre à l''épreuve vos compétences en cybersécurité et courrez la chance de gagner des accessoire d''ordinateur.', 'Anfithéâtre du Collège', '2027-02-19 08:00', '2027-02-19 21:00', 3, 'PUBLIE', 1, 2),
('Initiation au goalball', 'Venez découvrir la discipline sportive du goalball avec notre athlète résident.', 'Gym du Collège', '2027-04-10 16:00', '2027-04-10 17:45', 20, 'PUBLIE', 2, 2);

INSERT INTO inscription (etudiant_id, evenement_id, statut)
VALUES
(3, 1, 'PRESENT'),
(4, 1, 'PRESENT'),
(5, 1, 'ABSENT'),
(6, 1, 'ANNULEE'),
(3, 3, 'EN_ATTENTE'),
(4, 3, 'CONFIRMEE'),
(5, 4, 'REFUSEE'),
(6, 4, 'CONFIRMEE'),
(3, 7, 'CONFIRMEE'),
(4, 7, 'CONFIRMEE'),
(5, 7, 'CONFIRMEE'),
(6, 8, 'EN_ATTENTE');