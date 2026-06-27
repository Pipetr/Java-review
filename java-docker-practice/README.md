# Java Interview Prep — Docker Practice Environment

This sets up everything you need for the 10-Day plan in one `docker compose up`: a Java dev container, an Oracle Database container for the PL/SQL days, and a Tomcat container for the Servlet days. Nothing gets installed on your actual machine except Docker itself.

## What's in here
```
java-docker-practice/
├── docker-compose.yml          ← defines all 3 containers
├── Dockerfile                  ← builds the "devbox" Java dev container
├── db-init/
│   └── 001_schema.sql          ← auto-creates the practice DB schema on first run
├── webapps/                    ← shared folder — drop .war files here, Tomcat auto-deploys
└── workspace/                  ← your actual code, mounted into devbox at /workspace
    ├── practice-app/           ← plain Maven project: multithreading + JDBC practice
    └── servlet-app/            ← Maven WAR project: Servlet practice (Day 6-7)
```

---

## Step 0 — Install Docker
If you don't have it already: install **Docker Desktop** (Windows/Mac) or **Docker Engine + Compose plugin** (Linux) from docker.com. This setup works on Intel and Apple Silicon Macs natively — no extra VM tricks needed.

Verify it's working:
```bash
docker --version
docker compose version
```

## Step 1 — Get the files in place
Unzip the project folder anywhere you like, then open a terminal in it:
```bash
cd java-docker-practice
```

## Step 2 — Build the dev container
```bash
docker compose build
```
This builds `devbox` (JDK 21 + Maven) from the Dockerfile. Oracle and Tomcat use pre-built public images, so there's nothing to build for those.

## Step 3 — Start everything
```bash
docker compose up -d
```
This starts all three containers in the background. **The first startup takes 2-5 minutes** because Oracle has to initialize a fresh database — this only happens once; restarts after that are fast.

Watch it come up:
```bash
docker compose logs -f oracle-db
```
Wait until you see `DATABASE IS READY TO USE!`, then `Ctrl+C` to stop following the logs (the container keeps running).

## Step 4 — Verify the database schema loaded
```bash
docker exec -it oracle-db sqlplus practice/practice123@localhost/FREEPDB1
```
Then at the `SQL>` prompt:
```sql
SELECT * FROM employees;
```
You should see the 4 sample employees from `db-init/001_schema.sql`. Type `exit` to leave sqlplus.

> **If the table doesn't exist:** check `docker compose logs oracle-db` for errors around `001_schema.sql`. The init script only runs on the database's *very first* startup — if you need to re-run it, wipe the volume with `docker compose down -v` and `docker compose up -d` again (this deletes all DB data and starts fresh).

## Step 5 — Get into your dev container
```bash
docker exec -it devbox bash
```
You're now in a shell with JDK 21, Maven, and your `workspace/` folder mounted at `/workspace`. Anything you edit on your host machine (in your normal editor/IDE) instantly shows up here, and vice versa.

## Step 6 — Run the smoke tests
Still inside devbox:
```bash
cd practice-app

# Confirm devbox can reach Oracle:
mvn -q compile exec:java -Dexec.mainClass="com.practice.JdbcSmokeTest"

# Confirm multithreaded code runs correctly:
mvn -q compile exec:java -Dexec.mainClass="com.practice.PingPong"
```
If both print sensible output, your whole environment — Java, Maven, Oracle, networking — is confirmed working end to end.

## Step 7 — Day 1-5 workflow (core Java, multithreading, JDBC, PL/SQL)
Just write `.java` files inside `workspace/practice-app/src/main/java/com/practice/` (in your normal editor on your host machine), then from the devbox shell:
```bash
mvn -q compile exec:java -Dexec.mainClass="com.practice.YourClassName"
```
For the PL/SQL practice problems (`PLSQL_Practice_Problems.md`), run them directly against the database:
```bash
docker exec -it oracle-db sqlplus practice/practice123@localhost/FREEPDB1
```
Paste in procedures, functions, triggers, etc. straight from that file — it uses the exact same `employees`/`departments` schema that's already loaded.

## Step 8 — Day 6-7 workflow (Servlets)
The `servlet-app` folder is a ready-to-build WAR with one working endpoint (`/hello`). From inside devbox:
```bash
cd /workspace/servlet-app
mvn package
cp target/servlet-app.war /webapps/
```
Tomcat watches that folder and auto-deploys within a few seconds. Open in your browser:
```
http://localhost:8080/servlet-app/
http://localhost:8080/servlet-app/hello
```
Add new servlets under `src/main/java/com/practice/web/`, rebuild, re-copy the WAR, refresh.

## Step 9 — Bonus Days 11-12 workflow (Spring Boot)
Spring Boot apps run their own embedded server, so you don't need the Tomcat container for this. Inside devbox:
```bash
cd /workspace
curl https://start.spring.io/starter.zip \
  -d type=maven-project -d language=java -d javaVersion=21 \
  -d dependencies=web,data-jpa -d name=spring-practice -o spring-practice.zip
unzip spring-practice.zip -d spring-practice
cd spring-practice
mvn spring-boot:run
```
The app listens on port 8080 *inside* devbox, which is mapped to **`localhost:8081`** on your machine (so it doesn't collide with the Tomcat container). Visit `http://localhost:8081` once you've added a `@RestController`.

## Everyday commands cheat-sheet
| Action | Command |
|---|---|
| Start everything | `docker compose up -d` |
| Stop everything (keeps data) | `docker compose stop` |
| Stop and remove containers (keeps data) | `docker compose down` |
| Full reset, including DB data | `docker compose down -v` |
| Shell into devbox | `docker exec -it devbox bash` |
| sqlplus into Oracle | `docker exec -it oracle-db sqlplus practice/practice123@localhost/FREEPDB1` |
| View logs for a service | `docker compose logs -f <service>` |

## Optional: a GUI for the database
If you'd rather browse tables visually than use `sqlplus`, install **DBeaver** (free) or **Oracle SQL Developer** on your actual machine (not in a container) and connect with:
- Host: `localhost`, Port: `1521`, Service name: `FREEPDB1`
- User: `practice`, Password: `practice123`

## Troubleshooting
- **`oracle-db` never becomes healthy:** give it more time on first start (check `docker compose logs oracle-db`); Oracle's first boot is genuinely slow. Make sure you have at least ~4GB of RAM allocated to Docker.
- **`devbox` can't resolve `oracle-db`:** make sure all three services are defined in the same `docker-compose.yml` and you started them together with `docker compose up` — Docker's internal DNS only works between containers on the same compose network.
- **Port already in use (1521, 8080, or 8081):** something else on your machine is already using that port. Either stop it, or change the left-hand side of the port mapping in `docker-compose.yml` (e.g. `"1522:1521"`) and adjust connection strings accordingly.
