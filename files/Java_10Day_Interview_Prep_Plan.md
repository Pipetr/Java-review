# 10-Day Java Application Developer Interview Prep Plan

This plan is built directly from your job description. It leans toward **enterprise/legacy Java** (Servlets, JDBC, multi-threading, Oracle PL/SQL, MS Access) rather than modern frameworks like Spring Boot — because that's what the posting actually asks for. Each day is ~3-4 hours, split into **Study (theory)** and **Build (hands-on)**. Adjust the pace if you have more or less time before the interview.

## Before You Start — Environment Setup
- **JDK 17 or 21** (LTS) + an IDE: IntelliJ IDEA Community or Eclipse
- **A database**: Oracle XE (closest to the job) if you can install it; otherwise PostgreSQL or H2 work fine for JDBC practice, but skim Oracle-specific PL/SQL syntax separately
- **Apache Tomcat** (9 or 10) for Servlets
- **MS Access** (or LibreOffice Base as a free substitute if you don't have MS Office)
- A scratch GitHub repo or local folder to keep all your exercises — you can point to it in the interview as proof of practice

---

## Day 1 — Core Java Refresher
**Why it matters:** "Strong programmer, primary language Java" — they'll likely start with fundamentals.

**Study:**
- OOP pillars (encapsulation, inheritance, polymorphism, abstraction) with real examples
- Collections Framework: `ArrayList` vs `LinkedList`, `HashMap` vs `TreeMap` vs `LinkedHashMap`, `Set` variants
- Exception handling: checked vs unchecked, custom exceptions, try-with-resources
- `String` vs `StringBuilder`, immutability, `equals()`/`hashCode()` contract

**Build:**
1. Console-based **Inventory Manager**: add/remove/search items using `HashMap<String, Item>`, sort by price using `Comparator`.
2. Create a custom exception (`InsufficientStockException`) and wire it into the inventory app.
3. Write a short program demonstrating *why* overriding `equals()` without `hashCode()` breaks `HashMap` lookups.

**Checkpoint question to answer aloud:** "Walk me through how a `HashMap` works internally." (They'll likely ask something like this.)

---

## Day 2 — Java Deep Dive: Generics, Interfaces, I/O
**Why it matters:** "Must be able to learn other languages quickly" implies they want someone with solid abstraction skills, not just syntax memorization.

**Study:**
- Generics: generic classes/methods, bounded types (`<T extends Comparable<T>>`)
- Interfaces vs abstract classes; default methods
- Design patterns commonly tested: Strategy, Factory, Singleton, DAO
- File I/O: `BufferedReader`/`Writer`, reading/writing CSV, `try-with-resources`

**Build:**
1. Generic `Stack<T>` and `Queue<T>` from scratch (no `java.util` shortcuts) to prove you understand the mechanics.
2. Implement the **Strategy pattern**: a `DiscountStrategy` interface with 2-3 implementations (e.g., `PercentageDiscount`, `FlatDiscount`) applied to your Day 1 inventory items.
3. Read a CSV of "employees" into Java objects, then write a filtered subset back out to a new CSV.

---

## Day 3 — Multi-threading & Concurrency
**Why it matters:** Explicitly named in the job description ("Excellent knowledge of Java platform: Servlets, multi-threading, JDBC").

**Study:**
- `Thread` vs `Runnable` vs `Callable`
- `synchronized` keyword, intrinsic locks, `wait()`/`notify()`/`notifyAll()`
- `ExecutorService`, thread pools (`Executors.newFixedThreadPool`, etc.)
- Concurrent collections: `ConcurrentHashMap`, `CopyOnWriteArrayList`
- Race conditions, deadlocks, and how to avoid them

**Build:**
1. Classic **Producer-Consumer** problem using `BlockingQueue`.
2. Thread-safe **bank account simulator**: multiple threads deposit/withdraw concurrently; demonstrate the bug *without* synchronization, then fix it.
3. Use `ExecutorService` to process a list of files (or simulated tasks) in parallel and aggregate results with `Future`.

**Checkpoint question:** "What's the difference between `synchronized` and using a `Lock`? When would you choose one over the other?"

**Extra practice:** See the companion file `Java_Multithreading_Practice.md` for 8 additional drills with full worked solutions (alternating-thread printing, deadlock-then-fix, `CountDownLatch`, `ReadWriteLock`, and more).

---

## Day 4 — JDBC Fundamentals
**Why it matters:** Named explicitly. This is almost certainly a hands-on topic in the interview.

**Study:**
- JDBC architecture: `DriverManager`, `Connection`, `Statement` vs `PreparedStatement` (and why prepared statements prevent SQL injection)
- `ResultSet` navigation, `CallableStatement` for stored procedures
- Transactions: `commit()`, `rollback()`, `setAutoCommit(false)`
- Connection pooling concepts (even if you just discuss HikariCP/Apache DBCP conceptually)
- Proper resource cleanup (try-with-resources for `Connection`/`Statement`/`ResultSet`)

**Build:**
1. Create an `EMPLOYEES` table; build a console CRUD app (Create/Read/Update/Delete) using `PreparedStatement` only.
2. Add a transaction scenario: transfer "budget" between two departments, and force a rollback if a check fails mid-transaction.
3. Write a small `ConnectionManager` helper class that simulates pooling (reuses a fixed set of connections).

---

## Day 5 — PL/SQL & Oracle
**Why it matters:** "Proficient PL/SQL skills; good understanding of Oracle is an asset" — this is likely a separate scored section of the interview.

**Study:**
- PL/SQL block structure (`DECLARE`/`BEGIN`/`EXCEPTION`/`END`)
- Stored procedures vs functions, parameters (`IN`/`OUT`/`IN OUT`)
- Cursors (implicit/explicit), `%ROWTYPE`, `%TYPE`
- Triggers (`BEFORE`/`AFTER`, row-level vs statement-level)
- Packages, basic exception handling (`WHEN OTHERS`, custom exceptions with `RAISE_APPLICATION_ERROR`)
- Indexes and basic query tuning concepts (`EXPLAIN PLAN`) — good to mention even briefly

**Build:**
1. Write a stored procedure `GIVE_RAISE(emp_id, percentage)` that updates salary with validation.
2. Write a trigger that logs every `UPDATE` on `EMPLOYEES` into an `EMPLOYEES_AUDIT` table.
3. Call your stored procedure **from Java** using `CallableStatement` — this ties Day 4 and Day 5 together, which is exactly the cross-cutting skill they're testing for.

> If you don't have Oracle installed, do the syntax/logic exercises on paper or in any SQL editor, then specifically read up on 3-4 ways Oracle PL/SQL differs from standard SQL/T-SQL (e.g., `DUAL` table, sequences via `NEXTVAL`, `ROWNUM`) so you're not caught off guard.

**Extra practice:** See the companion file `PLSQL_Practice_Problems.md` for 8 additional problems with full solutions (stored procedures, functions, triggers, cursors, packages, and exception handling).

---

## Day 6 — Servlets & Web Fundamentals
**Why it matters:** Explicitly named alongside multi-threading and JDBC — these three together suggest this is a classic Java EE/Servlet shop.

**Study:**
- Servlet lifecycle (`init()`, `service()`, `destroy()`)
- `HttpServlet`: `doGet()` vs `doPost()`, `HttpServletRequest`/`HttpServletResponse`
- Session management: cookies vs `HttpSession`
- `web.xml` configuration vs annotation-based (`@WebServlet`)
- Filters and Listeners (briefly — good to recognize, not necessarily master)

**Build:**
1. Deploy a "Hello Servlet" on Tomcat to confirm your environment works end-to-end.
2. Build a simple login servlet that sets an `HttpSession` attribute on success and a filter that blocks access to a "dashboard" servlet if not logged in.
3. Build a basic form (HTML) that POSTs to a servlet, validates input server-side, and shows errors back on the page.

---

## Day 7 — Mini Project: Servlets + JDBC (MVC-style CRUD App)
**Why it matters:** This is the integration test — it mirrors "design/develop application software solutions" from the job description and is the kind of thing they may ask you to whiteboard or extend live.

**Study:**
- MVC pattern in a Servlet context (Servlet = Controller, JSP = View, POJOs/DAO = Model)
- DAO (Data Access Object) pattern — separating SQL from business logic

**Build — "Employee Management" Web App:**
1. `EmployeeDAO` class wrapping all JDBC calls (reuse Day 4 logic).
2. Servlets: `ListEmployeesServlet`, `AddEmployeeServlet`, `EditEmployeeServlet`, `DeleteEmployeeServlet`.
3. Simple JSP pages to display the employee list and forms.
4. Add basic input validation and a friendly error page.

This single project, if you can talk through it confidently, demonstrates almost every required skill in the job description at once. Be ready to explain *why* you separated the DAO from the Servlet (testability, maintainability).

> Keep this project handy — on Bonus Day 12 you'll rebuild it in Spring Boot, which makes for a great "I know the manual way and the framework way" talking point in the interview.

---

## Day 8 — SDLC, Testing, Debugging & Performance
**Why it matters:** "Analyze program performance... revise logic as needed," "coordinate functional specification testing," and "prioritize conflicting demands" are all process/soft-skill bullets — they'll ask behavioral questions about these.

**Study:**
- Basics of JUnit (5): `@Test`, assertions, `@BeforeEach`/`@AfterEach`
- Logging with `java.util.logging` or `log4j` instead of `System.out.println`
- Reading a stack trace methodically; common debugging workflow in an IDE (breakpoints, watches, step-over/into)
- What a "functional specification" looks like and how developers usually contribute to one
- Basic performance concepts: Big-O intuition, N+1 query problem, why connection leaks slow systems down

**Build:**
1. Write JUnit tests for your `EmployeeDAO` (use an in-memory DB like H2 for test isolation if possible).
2. Add logging throughout your Day 7 app instead of print statements.
3. Deliberately introduce an N+1 query bug into a small piece of code, recognize it, and fix it — be ready to explain this exact scenario verbally.

**Behavioral prep (write short STAR-format answers):**
- A time you had to prioritize conflicting deadlines
- A time you diagnosed a tricky production bug
- A time you had to support an end user who wasn't technical

---

## Day 9 — MS Access & Visual Programming
**Why it matters:** "Excellent MS Access skills and other visual programming languages" is unusual for a Java-heavy role — it signals this company likely has older internal tools or reporting built in Access alongside the Java systems. Don't skip this.

**Study:**
- MS Access basics: Tables, relationships, primary/foreign keys
- Queries: Select queries, parameter queries, and how Access SQL differs slightly from standard SQL
- Forms and Reports: bound vs unbound controls
- Macros and basic VBA: event-driven programming (`Form_Load`, button `OnClick`)

**Build:**
1. Build a small Access database (e.g., "Customer Orders") with 2-3 related tables.
2. Create a parameter query and a simple report based on it.
3. Write one VBA macro that validates a form field before saving (e.g., "Order Date cannot be in the future").
4. If you don't have Access, do the same exercise in LibreOffice Base, and separately skim what VB.NET/WinForms look like — interviewers asking about "other visual programming languages" are usually just checking you're comfortable with GUI/event-driven concepts, not specifically Access.

---

## Day 10 — Mock Interview & Final Review
**Why it matters:** Consolidation day. Go in confident, not cramming new material.

**Morning — Targeted review (1-2 hrs):**
- Skim your own notes/code from Days 1-9
- Re-read your Day 7 mini-project code out loud as if explaining it to an interviewer

**Afternoon — Mock interview (1-2 hrs):**
Answer these out loud, ideally to another person or recorded:
1. "Explain the difference between `==` and `.equals()`."
2. "How would you prevent two threads from corrupting shared data?"
3. "Walk me through what happens when a browser submits a form to your servlet."
4. "How do you prevent SQL injection in JDBC?"
5. "Write a PL/SQL trigger that prevents salary decreases." (whiteboard/paper)
6. "Tell me about a time you had to learn a new technology quickly." (ties to "must learn other languages quickly")
7. "How do you handle a situation where two managers give you conflicting priorities?"
8. "Describe a bug that took you a long time to find. What was your process?"

**Closing prep:**
- Prepare 2-3 thoughtful questions for them (e.g., "What does the current Java/Oracle stack look like, and are there plans to modernize it?", "What does after-hours support typically look like in this role?")
- Pack: resume copies, notebook, list of your practice projects in case they ask for examples

---

---

## Bonus Day 11 — Spring Core & Dependency Injection
**Why it matters:** The job description itself doesn't mention Spring — it reads like a Servlets/JDBC/Oracle shop, which may be a genuinely legacy stack. But Spring is the de facto standard across most Java teams today, and many interviewers ask about it anyway just to gauge your broader range, even when their own codebase doesn't use it. Worth knowing, not worth over-indexing on.

**Study:**
- Inversion of Control (IoC) and Dependency Injection — the core idea, and why it helps testability
- Spring Beans, the `ApplicationContext`, bean lifecycle
- Annotation-based wiring: `@Component`, `@Service`, `@Repository`, `@Autowired`, `@Qualifier`
- Java-based configuration (`@Configuration`, `@Bean`) — and that older shops may still use XML config, so recognize it even if you don't write it
- Bean scopes (singleton vs prototype) and `@PostConstruct`/`@PreDestroy`

**Build:**
1. Take your Day 2 Strategy pattern (`DiscountStrategy` implementations) and convert it into a Spring-managed setup: annotate each implementation with `@Service`/`@Qualifier`, and inject the right one into a `PricingService` via constructor injection.
2. Spin up a plain Spring (non-Boot) project with Java-based config; fetch a bean from the `ApplicationContext` and print it to confirm the wiring works.
3. Say out loud, in your own words, how this differs from manually instantiating objects with `new` everywhere — that contrast is exactly what interviewers want to hear you articulate.

---

## Bonus Day 12 — Spring Boot, Spring MVC & Spring Data
**Why it matters:** This ties directly back to your Day 4-7 work. Being able to say "I built this by hand with Servlets and JDBC, and here's the same thing in Spring Boot" is a strong signal of depth — it shows you understand what the framework is actually doing for you, not just how to use it.

**Study:**
- What Spring Boot's auto-configuration and starters actually remove (manual Tomcat setup, manual bean wiring, boilerplate config)
- `@SpringBootApplication`, the embedded server, `application.properties`/`.yml`
- Spring MVC: `@RestController`, `@GetMapping`/`@PostMapping`, `@RequestParam`/`@PathVariable`, `@RequestBody`
- Spring Data JPA: `@Entity`, `@Id`, repository interfaces (`JpaRepository`), derived query methods — contrast this with your hand-written JDBC DAO
- Where the Servlet still lives underneath Spring MVC (the `DispatcherServlet`) — a great "I understand what's under the hood" point to make

**Build:**
1. Generate a Spring Boot project (start.spring.io) with Web + JPA + H2 (or Oracle) dependencies.
2. Rebuild your Day 7 "Employee Management" app as a Spring Boot REST API: `Employee` entity, `EmployeeRepository extends JpaRepository<Employee, Long>`, `EmployeeController` with CRUD endpoints.
3. Put your hand-written `EmployeeDAO` (Day 7) side-by-side with the one-line `JpaRepository` methods. Be ready to explain the trade-off: less boilerplate vs. less visibility into the actual SQL being run.

**Interview talking point:** Since the JD lists Servlets and JDBC by name rather than Spring, this is probably an established codebase, not a greenfield one. Framing it as "comfortable maintaining what you already have, and able to bring modernization ideas later" lands better than implying you'd want to rewrite things on day one.

---

## Companion Practice Files
Two extra files go with this plan, referenced from Day 3 and Day 5 above:
- `Java_Multithreading_Practice.md` — 8 problems with full solutions
- `PLSQL_Practice_Problems.md` — 8 problems with full solutions

---

## Quick Reference — Topic-to-Day Map
| Job Requirement | Covered On |
|---|---|
| Java platform / OOP | Day 1-2 |
| Multi-threading | Day 3 |
| JDBC | Day 4, 7 |
| PL/SQL / Oracle | Day 5 |
| Servlets | Day 6, 7 |
| Application design / SDLC / testing / performance | Day 8 |
| MS Access / visual programming | Day 9 |
| Prioritization / soft skills / end-user support | Day 8, 10 |
| Spring / Spring Boot *(not in the JD, but commonly expected)* | Bonus Day 11-12 |

Good luck — you've got a solid week and a half ahead of you, and by Day 7 you'll have a real working project to talk through, which will carry a lot of weight in the interview.
