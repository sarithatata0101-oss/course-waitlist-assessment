package com.example.waitlist;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;
import static com.example.waitlist.CourseService.Result.*;

class CourseServiceTest {

    // Creates a course and marks the supplied students as eligible
    private CourseService createCourse(
            int capacity,
            String... studentIds) {

        CourseService course = new CourseService(capacity);

        for (String studentId : studentIds) {
            course.setPrerequisiteCompleted(studentId, true);
        }

        return course;
    }


    // TEST 1: Student enrolls when a seat is available
    @Test
    void availableCapacity() {

        CourseService course = createCourse(2, "A");

        CourseService.Result result = course.enroll("A");

        assertEquals(ENROLLED, result);

        assertEquals(
                List.of("A"),
                course.enrolled()
        );
    }


    // TEST 2: Full capacity and duplicate enrollment requests
    @Test
    void fullCapacityAndDuplicates() {

        CourseService course = createCourse(1, "A", "B");

        // Student A gets the only available seat
        assertEquals(ENROLLED, course.enroll("A"));

        // Student B joins the waitlist
        assertEquals(WAITLISTED, course.enroll("B"));

        // Student B tries again
        assertEquals(
                ALREADY_WAITLISTED,
                course.enroll("B")
        );

        // Student A tries again
        assertEquals(
                ALREADY_ENROLLED,
                course.enroll("A")
        );

        // Waitlist must contain B only once
        assertEquals(
                List.of("B"),
                course.waitlist()
        );
    }


    // TEST 3: FIFO waitlist promotion
    @Test
    void fifoPromotion() {

        CourseService course = createCourse(1, "A", "B", "C");

        // A enrolls; B and C join the waitlist
        course.enroll("A");
        course.enroll("B");
        course.enroll("C");

        // A drops the course
        assertEquals(DROPPED, course.drop("A"));

        // B joined the waitlist before C
        assertEquals(
                List.of("B"),
                course.enrolled()
        );

        // C remains on the waitlist
        assertEquals(
                List.of("C"),
                course.waitlist()
        );
    }


    // TEST 4: Skip an ineligible waiting student
    @Test
    void ineligibleWaiterRetainedAndSkipped() {

        CourseService course = createCourse(1, "A", "B", "C");

        course.enroll("A");
        course.enroll("B");
        course.enroll("C");

        // B becomes ineligible while waiting
        course.setPrerequisiteCompleted("B", false);

        // A drops the course
        course.drop("A");

        // B is skipped, so C gets the seat
        assertEquals(
                List.of("C"),
                course.enrolled()
        );

        // B remains on the waitlist
        assertEquals(
                List.of("B"),
                course.waitlist()
        );

        // B completes the prerequisite again
        course.setPrerequisiteCompleted("B", true);

        // C drops the course
        course.drop("C");

        // B is now eligible and gets the seat
        assertEquals(
                List.of("B"),
                course.enrolled()
        );
    }


    // TEST 5: Prerequisite failures and invalid requests
    @Test
    void prerequisiteAndInvalidRequests() {

        CourseService course = createCourse(1, "A");

        // X has not completed the prerequisite
        assertEquals(
                INELIGIBLE,
                course.enroll("X")
        );

        // Invalid enrollment request
        assertEquals(
                INVALID,
                course.enroll(null)
        );

        // Invalid drop request
        assertEquals(
                INVALID,
                course.drop(" ")
        );

        // X was never enrolled
        assertEquals(
                NOT_ENROLLED,
                course.drop("X")
        );

        // A enrolls successfully
        assertEquals(
                ENROLLED,
                course.enroll("A")
        );

        // A drops successfully
        assertEquals(
                DROPPED,
                course.drop("A")
        );

        // A tries to drop again
        assertEquals(
                NOT_ENROLLED,
                course.drop("A")
        );

        // Course should now be empty
        assertTrue(course.enrolled().isEmpty());
    }


    // TEST 6: Multiple students enrolling concurrently
    @Test
    void concurrentEnrollmentNeverExceedsCapacity()
            throws Exception {

        CourseService course = new CourseService(3);

        // Create 30 eligible students
        for (int i = 0; i < 30; i++) {

            String studentId = "L" + i;

            course.setPrerequisiteCompleted(studentId, true);
        }

        // Create a thread pool with 8 threads
        ExecutorService executor =
                Executors.newFixedThreadPool(8);

        try {

            List<Callable<CourseService.Result>> tasks =
                    new ArrayList<>();

            // Prepare 30 enrollment requests
            for (int i = 0; i < 30; i++) {

                String studentId = "L" + i;

                tasks.add(() -> course.enroll(studentId));
            }

            // Execute all requests
            var results = executor.invokeAll(tasks);

            // Verify every task completed
            for (var result : results) {
                assertNotNull(result.get());
            }

            // Only 3 students can be enrolled
            assertEquals(3, course.enrolled().size());

            // Remaining 27 students must be waiting
            assertEquals(27, course.waitlist().size());

            // Ensure there are no duplicate students
            Set<String> allStudents = new HashSet<>();

            allStudents.addAll(course.enrolled());
            allStudents.addAll(course.waitlist());

            assertEquals(30, allStudents.size());

        } finally {

            // Shut down the thread pool
            executor.shutdownNow();
        }
    }
}