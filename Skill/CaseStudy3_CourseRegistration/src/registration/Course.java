package registration;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Sealed base abstraction establishing a closed contract over university course categories.
 * Only {@link RegularCourse}, {@link LabCourse}, {@link ElectiveCourse}, and {@link ResearchCourse}
 * are permitted subtypes.
 */
public sealed abstract class Course implements Registerable, PrerequisiteCheckable
        permits RegularCourse, LabCourse, ElectiveCourse, ResearchCourse {

    private final String courseCode;
    private final String title;
    private final int credits;
    private final int maxSeats;
    private final List<String> prerequisites;
    private final Set<String> enrolledStudents = new LinkedHashSet<>();

    protected Course(String courseCode, String title, int credits, int maxSeats, List<String> prerequisites) {
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("courseCode must be non-blank.");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must be non-blank.");
        }
        if (credits <= 0 || maxSeats <= 0) {
            throw new IllegalArgumentException("credits and maxSeats must be positive.");
        }
        this.courseCode = courseCode;
        this.title = title;
        this.credits = credits;
        this.maxSeats = maxSeats;
        this.prerequisites = prerequisites == null ? List.of() : List.copyOf(prerequisites);
    }

    public String getCourseCode() { return courseCode; }
    public String getTitle() { return title; }
    public int getCredits() { return credits; }
    public int getMaxSeats() { return maxSeats; }
    public int getEnrolledCount() { return enrolledStudents.size(); }

    @Override
    public boolean hasAvailableSeat() {
        return enrolledStudents.size() < maxSeats;
    }

    @Override
    public void enrollStudent(String studentId) {
        Objects.requireNonNull(studentId, "studentId must not be null.");
        if (!hasAvailableSeat()) {
            throw new IllegalStateException("Course " + courseCode + " is full.");
        }
        if (!enrolledStudents.add(studentId)) {
            throw new IllegalStateException("Student " + studentId + " is already enrolled in " + courseCode);
        }
    }

    @Override
    public void dropStudent(String studentId) {
        Objects.requireNonNull(studentId, "studentId must not be null.");
        if (!enrolledStudents.remove(studentId)) {
            throw new IllegalStateException("Student " + studentId + " is not enrolled in " + courseCode);
        }
    }

    @Override
    public List<String> getRequiredPrerequisites() {
        return prerequisites;
    }

    @Override
    public boolean satisfiesPrerequisites(Set<String> completedCourseCodes) {
        Objects.requireNonNull(completedCourseCodes, "completedCourseCodes must not be null.");
        return completedCourseCodes.containsAll(prerequisites);
    }

    public Set<String> getEnrolledStudentsSnapshot() {
        return Collections.unmodifiableSet(enrolledStudents);
    }
}
