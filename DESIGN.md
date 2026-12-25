# Design specification

## Boundary and API
One in-memory `CourseService` instance represents one offering. Public operations: `setPrerequisiteCompleted(id, boolean)`, `enroll(id)`, `drop(id)`, and read-only snapshots `enrolled()` and `waitlist()`. `Result` enum returns explicit outcomes. `Main` provides a command-line demo.

## Data model and invariants
`capacity` is positive; `enrolled` is an insertion-ordered set; `waiting` is a deque; `eligible` tracks prerequisite completion. `enrolled.size() <= capacity`; enrolled and waiting never overlap; no duplicates. No persistence is provided.

## Promotion and prerequisites
Prerequisite completion is an assumed external fact, entered by a trusted caller. Enrollment is rejected when incomplete. At drop, scan the queue oldest-first for the earliest currently eligible learner. Skip but retain ineligible waiters. If none is eligible, leave the seat open. Rechecking eligibility occurs at promotion time. An eligible newcomer may fill a vacant seat if no eligible waiter can be promoted.

## Concurrency
All state mutations and snapshots synchronize on the service instance, preventing overbooking within a single process. No distributed locking or durable transactions.

## Tradeoffs
Small, deterministic implementation suited to a one-off assessment. A production service would need persistent transactions, authentication/authorization of prerequisite updates, observability, and an explicit cancellation operation for waitlisted learners.
