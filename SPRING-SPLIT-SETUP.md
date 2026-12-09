# Run the editable split backend

## Select a JDK after extracting the project

Each computer needs a JDK. Open `pom.xml` in IntelliJ as a Maven project.
Go to **File → Project Structure → Project → SDK**, select JDK 21, or use
**Download JDK** to install it. Under **Modules → Dependencies**, use
**Project SDK**. In the application run configuration, use **Project SDK**
for the JRE. Reload Maven after selecting the SDK.

## Run from Windows without IntelliJ

Set the database variables and API token in PowerShell, then run
`.\Run-Backend.cmd` from that same terminal. Set `JAVA_HOME` to the JDK
installation folder if Windows cannot find the JDK. The launcher uses the
Maven Wrapper, enables the split profile, and defaults to port 8080.

## Run from IntelliJ

Open this folder as a Maven project in IntelliJ. The split API lives in
`src/main/java/com/hotelmanagement/controller/RecordsController.java`.
It uses the existing dashboard database queries and the same database schema.

To run this source as the split backend, set `SPRING_PROFILES_ACTIVE=split-backend`,
`HOTEL_DB_URL`, `HOTEL_DB_USER`, `HOTEL_DB_PASSWORD` and `HOTEL_API_TOKEN` in
the IntelliJ run configuration for `HotelManagementApplication`. The split
profile defaults to port 8081 and exposes the token-protected records API.
The backend also accepts existing Aiven settings in `DB_HOST`, `DB_PORT`,
`DB_NAME`, `DB_USERNAME`, and `DB_PASSWORD`. Explicit `HOTEL_DB_*`
settings take precedence. The frontend must use the same token. For two computers, set
`HOTEL_BIND_ADDRESS` to the backend computer's private IP.

Run the application without the split profile for the existing integrated
Spring pages. The previously supplied standalone backend JAR remains available
in `target` and already runs in split mode.
