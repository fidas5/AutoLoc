INSERT INTO agence (id_agence, nom, ville) VALUES (1, 'Tunis Centre', 'Tunis'), (2, 'Sousse Centre', 'Sousse'), (3, 'Tunis Sans Contrat', 'Tunis');
INSERT INTO client (id_client, nom, prenom) VALUES (1, 'Ben Ali', 'Amine'), (2, 'Trabelsi', 'Sarra'), (3, 'Mansour', 'Youssef'), (4, 'Hamdi', 'Ines'), (5, 'Saleh', 'Ahmed'), (6, 'Khalil', 'Nour'), (7, 'Sans', 'Reservation');
INSERT INTO vehicule (idvehicule, immatriculation, marque, modele, tarif_journalier, categorie, statut, agence_id_agence) VALUES
(1, 'DEMO-001', 'Renault', 'Clio', 90, 'CITADINE', 'DISPONIBLE', 1),
(2, 'DEMO-002', 'Peugeot', '208', 100, 'CITADINE', 'DISPONIBLE', 1),
(3, 'DEMO-003', 'Toyota', 'Yaris', 100, 'CITADINE', 'DISPONIBLE', 2),
(4, 'DEMO-004', 'Hyundai', 'i10', 80, 'CITADINE', 'MAINTENANCE', 1),
(5, 'DEMO-005', 'Kia', 'Sportage', 150, 'SUV', 'DISPONIBLE', 1),
(6, 'DEMO-006', 'Fiat', '500', 85, 'CITADINE', 'DISPONIBLE', 1);
INSERT INTO contrat (id_contrat, date_signature, montant_total, valide) VALUES
(1, '2026-12-01', 1200, true), (2, '2026-12-01', 800, true), (3, '2026-12-01', 500, true),
(4, '2026-12-01', 200, true), (5, '2026-12-01', 100, false);
INSERT INTO reservation (id_reservation, date_debut, date_fin, client_id_client, vehicule_idvehicule, contrat_id_contrat, statut) VALUES
(1, '2030-01-10', '2030-01-15', 1, 1, 1, 'CONFIRMEE'),
(2, '2030-01-20', '2030-01-25', 1, 1, 2, 'CONFIRMEE'),
(3, '2030-01-10', '2030-01-15', 2, 3, 3, 'CONFIRMEE'),
(4, CURRENT_DATE, DATEADD('DAY', 1, CURRENT_DATE), 1, 5, 4, 'CONFIRMEE'),
(5, CURRENT_DATE, DATEADD('DAY', 1, CURRENT_DATE), 2, 5, 5, 'CONFIRMEE'),
(6, '2030-01-10', '2030-01-15', 3, 2, NULL, 'ANNULEE'),
(7, '2030-02-01', '2030-02-02', 4, 2, NULL, 'CONFIRMEE'),
(8, '2030-02-03', '2030-02-04', 5, 2, NULL, 'CONFIRMEE'),
(9, '2030-02-05', '2030-02-06', 6, 2, NULL, 'CONFIRMEE'),
(10, '2030-01-01', '2030-01-09', 2, 6, NULL, 'CONFIRMEE');
