-- Plantillas de partida.
INSERT INTO templates (name, subject, body, created_at) VALUES
    ('PEDIDO_CONFIRMADO', 'Tu pedido ha sido confirmado',
     'Hola {{nombreUsuario}}, tu pedido {{numeroPedido}} ha sido confirmado.', CURRENT_TIMESTAMP),
    ('RESTABLECER_CLAVE', 'Solicitud de cambio de contrasena',
     'Hola {{nombreUsuario}}, hemos recibido una solicitud para cambiar tu contrasena. Si no has sido tu, ignora este mensaje.', CURRENT_TIMESTAMP),
    ('BIENVENIDA', 'Bienvenido a la plataforma',
     'Hola {{nombreUsuario}}, te damos la bienvenida a la plataforma.', CURRENT_TIMESTAMP);

-- Un par de notificaciones de ejemplo para tener algo que procesar al arrancar. Las plantillas se
-- referencian por nombre para no depender del id que asigne la BBDD.

-- Fallida con reintentos aun disponibles: el Batch deberia volver a intentarla.
INSERT INTO notifications (user_id, email, template_id, payload, status, channel, retry_count, scheduled_at, sent_at, created_at)
VALUES (4012, 'laura@correo.com',
        (SELECT id FROM templates WHERE name = 'PEDIDO_CONFIRMADO'),
        '{"nombreUsuario":"Laura","numeroPedido":"A-10025"}',
        'FAILED', 'EMAIL', 2, NULL, NULL, CURRENT_TIMESTAMP);

-- Pendiente sin enviar todavia.
INSERT INTO notifications (user_id, email, template_id, payload, status, channel, retry_count, scheduled_at, sent_at, created_at)
VALUES (4108, 'mateo@correo.com',
        (SELECT id FROM templates WHERE name = 'BIENVENIDA'),
        '{"nombreUsuario":"Mateo"}',
        'PENDING', 'EMAIL', 0, NULL, NULL, CURRENT_TIMESTAMP);
