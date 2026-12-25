package com.example.waitlist;

public final class Main {

    public static void main(String[] args) {

        // Step 1: Create a course with 2 available seats
        CourseService course = new CourseService(2);

        // Step 2: Mark students as eligible
        // This means they completed the prerequisite
        course.setPrerequisiteCompleted("A", true);
        course.setPrerequisiteCompleted("B", true);
        course.setPrerequisiteCompleted("C", true);

        // Step 3: Enroll Student A
        System.out.println("Student A: " + course.enroll("A"));

        // Step 4: Enroll Student B
        System.out.println("Student B: " + course.enroll("B"));

        // Step 5: Try enrolling Student C
        // Course is full, so C joins the waitlist
        System.out.println("Student C: " + course.enroll("C"));

        // Step 6: Display enrolled students
        System.out.println("Enrolled students: " + course.enrolled());

        // Step 7: Display waiting students
        System.out.println("Waiting students: " + course.waitlist());

        // Step 8: Student A drops the course
        System.out.println("Student A drops: " + course.drop("A"));

        // Step 9: Check the updated enrollment
        System.out.println("Enrolled students: " + course.enrolled());

        // Step 10: Check the updated waitlist
        System.out.println("Waiting students: " + course.waitlist());
    }
}
