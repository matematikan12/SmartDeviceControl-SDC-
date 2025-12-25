# SmartDeviceControl (SDC) —  course project

This project is a implementation aligned with the course technical assignment:

- **Client** → SOAP/WSDL (JAX-WS / Metro)
- **Application Server**: SOAP endpoint + "CORBA-like" business components (one operation = one component)
- **MQ**: in-memory message queue + worker (asynchronous execution)
- **DB**: H2 + JDBC, transactional updates (Command status + Device state + Result)

> Note about CORBA:
> Modern JDKs removed built-in CORBA. For a course demo we implement CORBA components as separate Java components in package `com.sdc.server.corba`
> preserving the architectural principle "one business operation = one component".

## Requirements
- JDK 17+
- Maven 3.9+
- IntelliJ IDEA (recommended)

## How to run

### 1) Start the server
From the project root:
```bash
mvn -q -pl sdc-server -am package
java -jar sdc-server/target/sdc-server-1.0.0.jar
```

Server prints:
- SOAP endpoint URL
- WSDL URL
- DB init logs
- MQ worker logs

### 2) Run the client (two concurrent clients)
Open a second terminal:
```bash
mvn -q -pl sdc-client -am package
java -jar sdc-client/target/sdc-client-1.0.0.jar
```

The client will:
- acquire a lock
- enqueue command
- poll for result
- release lock
and also start a second thread to demonstrate a conflict.

## SOAP WSDL
After server start:
- Service: `http://localhost:8080/sdc`
- WSDL: `http://localhost:8080/sdc?wsdl`

## DB Console (optional)
H2 is started in embedded mode (file database).
Data is stored in `./sdc-server/target/sdcdb`.

## 100% requirements notes
- Client provides **GUI (Swing)** and runs on Windows.
- Client publishes SOAP callback endpoint at `http://localhost:8090/callback`.
- Server performs SOAP callback after command execution when `replyToAddress` starts with `http`.
- ExecuteScenario operation is implemented to enqueue a batch of commands.
