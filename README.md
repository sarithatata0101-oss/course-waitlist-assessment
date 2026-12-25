# Course Waitlist Assessment

Java 17 / Maven single-course, in-memory prototype. No frontend, database, or Spring Boot required.

## Run

From this folder:

- `mvn test` runs the automated tests.
- `mvn package` builds the project.
- `java -cp target/classes com.example.waitlist.Main` runs the demonstration (after package).

In IntelliJ: File > Open > select the folder containing `pom.xml`; allow Maven to import; run `Main` or `CourseServiceTest`.

## Feature rules

- A learner must have a completed prerequisite recorded via `setPrerequisiteCompleted` before enrollment or promotion.
- One learner may appear at most once in enrolled or waitlisted lists.
- If capacity is full, eligible learners join the FIFO waitlist.
- When a seat opens, the oldest *currently eligible* waiter is promoted.
- A waiter who later becomes ineligible stays in their original queue position but is skipped. They can become eligible again later.
- Dropping only applies to enrolled learners. Dropping a waiter or unknown ID returns `NOT_ENROLLED` and does not change state.
- IDs are case-sensitive; blank/null IDs are invalid.

## Deliverables

See `DESIGN.md`, `AI_USE_RECORD.md`, and `LIMITATIONS.md`. Read and personalize the AI record and independently run the tests before submission.
