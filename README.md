# AquaLink assignment demo
Standalone Spring Boot 3.4.5 / Java 21 / MySQL project. Not a patch of your previous ZIP; uses a NEW database aqualink_fixed and new portal_* tables. Existing data and other modules are not migrated. No runtime test against MySQL performed.

1. Set spring.datasource.password in src/main/resources/application.properties to your MySQL password. MySQL user needs permission to create the database.
2. Eclipse: File > Import > Maven > Existing Maven Projects; select this folder. Run AqualinkApplication as Java/Spring Boot application.
3. Open http://localhost:8082. Register admin with AdminInvite2026, staff with StaffInvite2026, and citizen without a code. Change invitation codes in application.properties before any real deployment.
4. Citizen submits; admin assigns once; only that staff sees it. Admin sees history but no reassignment. Staff moves ASSIGNED -> IN_PROGRESS -> RESOLVED; admin closes. Concurrent assignment requests are serialized using a database row lock. Existing old history is not repaired or imported.

This is a minimal local development portal, not a production-ready deployment. Use HTTPS, CSRF protection, stronger provisioning and production security controls before deployment.
