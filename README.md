# FundFlow | Banking Simulator

A Java banking simulator with a web interface and a console client. Both use the same service and JDBC access layer. All amounts are simulated.

## Try the sample statement

Choose **View sample statement**, select the trip refund and open **Statement**. Search for Maya, inspect the resulting balance, or export the complete statement as CSV. The sample is read-only.

## Try a transfer

Choose **Create a practice account**. Use a fictional name and a new password you do not use elsewhere. Each account starts with ₹1,000 of simulated credit. Create a second account after signing out. Send ₹100.25 to the first username. Their balances should now be ₹899.75 for the sender and ₹1,100.25 for the recipient. Sign in to each account to see the two entries with the same transfer reference.

A signed-in customer can see their own statement and initiate transfers from their own account. The servlet reads the sender from the session. Only the recipient, amount, memo and reference come from the form.

## Run locally with Docker

Build from the directory containing this README.

```sh
docker build -t fundflow .
docker run --rm -p 127.0.0.1:8082:8080 fundflow
```

Open http://127.0.0.1:8082/ and use the sample button. H2 provides an in-memory database by default. Restarting the server resets all H2 data. The read-only sample comes from a separate JSON resource, so it always looks the same and never reveals registered users or edits.

H2 includes four fictional payees. To sign in as the seeded accounts arjun and maya, set DEMO_ARJUN and DEMO_MAYA to separate private passwords of 10–128 characters and pass them to Docker with `-e DEMO_ARJUN -e DEMO_MAYA` before the image name. Alternatively, register your own practice accounts.

## Deploy from GitHub

1. Create a repository such as **fundflow-banking-simulator**. Upload the extracted project contents. The root should contain Dockerfile, pom.xml and src. Keep target, local credentials, compiled WAR files and the optional demo launcher out of the repository.
2. In [Render](https://dashboard.render.com/), select New, then Web Service. Connect this GitHub repository and choose Docker. Keep the build and start commands at their defaults. The Dockerfile packages this app as ROOT.war.
3. Set PORT to 8080. On a public HTTPS service set PUBLIC_HTTPS to true to require secure session cookies. Keep that setting off for local HTTP. Use one instance for the in-memory demo.
4. Use the read-only sample or create a practice account after deployment. No preconfigured password is required. Leave DB_URL unset for the simplest demo. Check pricing before deploying.
5. Open the resulting HTTPS URL in a private browser window. Check the sample view, sign-out and normal login. Link this working URL and the source repository on your résumé.

[Render Docker guide](https://render.com/docs/docker) · [Service ports](https://render.com/docs/web-services)

## Optional persistent MySQL database

Create a separate empty database named bank on MySQL 8.4. Use a dedicated database user with CREATE, REFERENCES, SELECT, INSERT and UPDATE permissions for that database. The app initializes the schema when Tomcat starts. Configure runtime secrets on the hosting service.

| Setting | Purpose |
| --- | --- |
| DB_URL | jdbc:mysql://YOUR_HOST:3306/bank?sslMode=VERIFY_IDENTITY |
| DB_USER | Application database username |
| DB_PASSWORD | Its password |

Use the hostname from your provider and a TLS certificate chain trusted by the Java runtime. MySQL starts with no practice accounts. Register two before testing transfers. The visitor sample remains available separately. Restart after adding a fictional record and confirm it persists.

## Build and test without Docker

Use JDK 17 or 21, Maven 3.9 and Apache Tomcat 10.1. Open the folder as a Maven project. Run `mvn clean package`. Copy `target/bank.war` to Tomcat’s webapps directory. Start Tomcat in the same environment as the variables above. Open http://127.0.0.1:8080/bank/.

Run `mvn test` to use the isolated H2 test database. Tests exclude DB_URL so they cannot write to your configured MySQL instance.

To open the console after building, run this in the repository directory.

Windows
```bat
java -cp "target/bank/WEB-INF/classes;target/bank/WEB-INF/lib/*" demo.BankConsole
```

macOS and Linux
```sh
java -cp "target/bank/WEB-INF/classes:target/bank/WEB-INF/lib/*" demo.BankConsole
```

The console starts its own H2 database. To share data with the web client use the same MySQL configuration. Register a practice user first.

## How it works

- HomeServlet opens the JSP templates. JavaScript handles the forms and renders responses.
- RequestGuard adds browser security headers. AccessFilter checks the session token, permissions and sign-in limits. ApiServlet handles the POST actions.
- BankService validates the business rules. AccountDao runs parameterized SQL using JDBC. Read src/main/resources/schema.sql for the tables.
- Visitor reads only src/main/resources/visitor.json. No user database rows are used for this view.

Money is stored in integer paise. BankService locks both accounts in username order, verifies the available funds and posts two entries in one transaction. The database enforces a unique transfer reference per account. BankTest.rollsBackAfterDebit forces the second entry to fail. It checks that neither balance nor history changed. GuardTest covers permissions, password salts and attempt limits.

## Security and limits

Passwords are stored as salted PBKDF2-HMAC-SHA256 hashes. The Java API requires a session-bound CSRF token. Login rotates the session ID, sign-out invalidates it and inactive sessions expire after 15 minutes. The server uses an explicit permission list. The in-memory throttle allows six attempts per action and username and twenty per server-observed IP per minute, including successful attempts. A reverse proxy may make different visitors share that IP limit.

Use fictional information only. This educational project has no production auditing, password recovery, multi-factor authentication, distributed throttling or compliance review. Data loads are designed for small sample datasets. The repository includes Plus Jakarta Sans and Lucide with their license files under src/main/webapp.
