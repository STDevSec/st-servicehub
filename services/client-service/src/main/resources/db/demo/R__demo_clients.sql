-- Datos ficticios. Solo se cargan con el perfil "demo".
INSERT INTO clients (id, name, contact_email, phone) VALUES
    (1, 'Fonda Doña Lupita', 'lupita@example.com', '555-0101'),
    (2, 'Papelería El Sol', 'sol@example.com', '555-0102')
ON CONFLICT DO NOTHING;

SELECT setval(pg_get_serial_sequence('clients', 'id'), (SELECT MAX(id) FROM clients));
