INSERT INTO permissions(name)
VALUES
('CREATE_PRODUCT'),
('UPDATE_PRODUCT'),
('DELETE_PRODUCT'),
('VIEW_PRODUCTS'),
('MANAGE_USERS'),
('MANAGE_ROLES'),
('VIEW_ORDERS'),
('UPDATE_ORDER_STATUS'),
('VIEW_AUDIT_LOGS');

-- ADMINISTRADOR
-- Todos los permisos
INSERT INTO role_permissions(role_id, permission_id)

SELECT 
    r.id,
    p.id

FROM roles r
CROSS JOIN permissions p

WHERE r.name = 'ADMINISTRADOR'

ON CONFLICT DO NOTHING;

-- VENDEDOR
-- Gestión de productos y pedidos

INSERT INTO role_permissions(role_id, permission_id)

SELECT 
    r.id,
    p.id

FROM roles r
JOIN permissions p 
ON p.name IN (
    'CREATE_PRODUCT',
    'UPDATE_PRODUCT',
    'VIEW_PRODUCTS',
    'VIEW_ORDERS',
    'UPDATE_ORDER_STATUS'
)

WHERE r.name = 'VENDEDOR'

ON CONFLICT DO NOTHING;

-- CLIENTE
-- Consulta productos y pedidos propios

INSERT INTO role_permissions(role_id, permission_id)

SELECT 
    r.id,
    p.id

FROM roles r
JOIN permissions p 
ON p.name IN (
    'VIEW_PRODUCTS',
    'VIEW_ORDERS'
)

WHERE r.name = 'CLIENTE'

ON CONFLICT DO NOTHING;

-- SOPORTE
-- Atención de pedidos

INSERT INTO role_permissions(role_id, permission_id)

SELECT 
    r.id,
    p.id

FROM roles r
JOIN permissions p 
ON p.name IN (
    'VIEW_ORDERS',
    'UPDATE_ORDER_STATUS'
)

WHERE r.name = 'SOPORTE'

ON CONFLICT DO NOTHING;

-- AUDITOR
-- Solo lectura de auditoría

INSERT INTO role_permissions(role_id, permission_id)

SELECT 
    r.id,
    p.id

FROM roles r
JOIN permissions p
ON p.name = 'VIEW_AUDIT_LOGS'

WHERE r.name = 'AUDITOR'

ON CONFLICT DO NOTHING;
