-- =========================
-- DROP TABLES (correct order)
-- =========================

DROP TABLE IF EXISTS CommandResult;
DROP TABLE IF EXISTS DeviceStateHistory;
DROP TABLE IF EXISTS Command;
DROP TABLE IF EXISTS LockLease;
DROP TABLE IF EXISTS Device;

-- =========================
-- CREATE TABLES
-- =========================

CREATE TABLE Device (
  deviceId INT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  type VARCHAR(50) NOT NULL,
  zoneId VARCHAR(50),
  lastState VARCHAR(4000),
  lastSeenAt BIGINT,
  isActive BOOLEAN
);

CREATE TABLE Command (
  commandId INT PRIMARY KEY,
  deviceId INT NOT NULL,
  commandType VARCHAR(50) NOT NULL,
  payload VARCHAR(4000),
  status VARCHAR(30) NOT NULL,
  createdAt BIGINT NOT NULL,
  createdBy VARCHAR(100),
  correlationId VARCHAR(80),
  replyToAddress VARCHAR(255),
  lastUpdatedAt BIGINT NOT NULL,
  FOREIGN KEY (deviceId) REFERENCES Device(deviceId)
);

CREATE TABLE CommandResult (
  resultId INT PRIMARY KEY,
  commandId INT NOT NULL,
  executedAt BIGINT NOT NULL,
  resultCode VARCHAR(30) NOT NULL,
  resultMessage VARCHAR(1000),
  deviceStateAfter VARCHAR(4000),
  FOREIGN KEY (commandId) REFERENCES Command(commandId)
);

CREATE TABLE DeviceStateHistory (
  recordId INT PRIMARY KEY,
  deviceId INT NOT NULL,
  ts BIGINT NOT NULL,
  stateSnapshot VARCHAR(4000),
  sourceCommandId INT,
  FOREIGN KEY (deviceId) REFERENCES Device(deviceId)
);

CREATE TABLE LockLease (
  lockId INT PRIMARY KEY,
  resourceType VARCHAR(10) NOT NULL,
  resourceId VARCHAR(50) NOT NULL,
  ownerSessionId VARCHAR(80) NOT NULL,
  lockToken VARCHAR(120) NOT NULL,
  expiresAt BIGINT NOT NULL
);
