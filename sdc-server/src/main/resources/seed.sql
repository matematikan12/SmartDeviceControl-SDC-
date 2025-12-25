-- seed demo devices
INSERT INTO Device(deviceId, name, type, zoneId, lastState, lastSeenAt, isActive)
VALUES (1, 'Lamp-1', 'LIGHT', 'Z1', '{"power":"OFF"}', 0, TRUE);

INSERT INTO Device(deviceId, name, type, zoneId, lastState, lastSeenAt, isActive)
VALUES (2, 'Heater-1', 'HEATER', 'Z1', '{"mode":"ECO"}', 0, TRUE);