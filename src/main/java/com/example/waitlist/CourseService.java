package com.example.waitlist;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class CourseService {

    // Possible results of enrollment and drop requests
    public enum Result {
        ENROLLED,
        WAITLISTED,
        ALREADY_ENROLLED,
        ALREADY_WAITLISTED,
        INELIGIBLE,
        INVALID,
        DROPPED,
        NOT_ENROLLED
    }

    // Maximum number of students allowed in the course
    private final int capacity;

    public CourseService(int capacity) {

        if (capacity < 1) {
            throw new IllegalArgumentException(
                    "Capacity must be positive"
            );
        }

        this.capacity = capacity;
    }
    // Stores students who are currently enrolled
    private final Set<String> enrolled = new LinkedHashSet<>();

    // Stores students waiting for an available seat
    private final Deque<String> waiting = new ArrayDeque<>();

    // Stores students who completed the prerequisite
    private final Set<String> eligible = new HashSet<>();
    // Constructor: Creates a course with the given capacity



    // Records whether a student completed the prerequisite
    public synchronized void setPrerequisiteCompleted(
            String learnerId,
            boolean completed) {

        if (invalid(learnerId)) {
            throw new IllegalArgumentException(
                    "Learner ID required"
            );
        }

        if (completed) {
            eligible.add(learnerId);
        } else {
            eligible.remove(learnerId);
        }
    }


    // Handles student enrollment requests
    public synchronized Result enroll(String learnerId) {

        // Step 1: Validate student ID
        if (invalid(learnerId)) {
            return Result.INVALID;
        }

        // Step 2: Check whether already enrolled
        if (enrolled.contains(learnerId)) {
            return Result.ALREADY_ENROLLED;
        }

        // Step 3: Check whether already waiting
        if (waiting.contains(learnerId)) {
            return Result.ALREADY_WAITLISTED;
        }

        // Step 4: Check prerequisite completion
        if (!eligible.contains(learnerId)) {
            return Result.INELIGIBLE;
        }

        // Step 5: Give eligible waiting students priority
        promote();

        // Step 6: Enroll if a seat is available
        if (enrolled.size() < capacity) {
            enrolled.add(learnerId);
            return Result.ENROLLED;
        }

        // Step 7: Otherwise, join the waitlist
        waiting.addLast(learnerId);

        return Result.WAITLISTED;
    }


    // Handles student drop requests
    public synchronized Result drop(String learnerId) {

        // Step 1: Validate student ID
        if (invalid(learnerId)) {
            return Result.INVALID;
        }

        // Step 2: Remove student from enrollment
        if (!enrolled.remove(learnerId)) {
            return Result.NOT_ENROLLED;
        }

        // Step 3: Promote an eligible waiting student
        promote();

        return Result.DROPPED;
    }


    // Promotes eligible students from the waitlist
    private void promote() {

        // Continue while seats are available
        while (enrolled.size() < capacity) {

            String nextStudent = null;

            // Find the earliest eligible waiting student
            for (String studentId : waiting) {

                if (eligible.contains(studentId)) {

                    nextStudent = studentId;

                    break;
                }
            }

            // No eligible student is waiting
            if (nextStudent == null) {
                break;
            }

            // Remove student from the waitlist
            waiting.remove(nextStudent);

            // Enroll the promoted student
            enrolled.add(nextStudent);
        }
    }


    // Checks whether the student ID is invalid
    private static boolean invalid(String learnerId) {

        return learnerId == null || learnerId.isBlank();
    }


    // Returns the currently enrolled students
    public synchronized List<String> enrolled() {

        return new ArrayList<>(enrolled);
    }


    // Returns the waiting students
    public synchronized List<String> waitlist() {

        return new ArrayList<>(waiting);
    }


    // Returns the maximum course capacity
    public int capacity() {

        return capacity;
    }
}