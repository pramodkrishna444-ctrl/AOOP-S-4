package registration;

import java.util.List;
import java.util.Set;

/**
 * Verifies role interfaces, ISP-driven lightweight unit testing, and sealed class exhaustive policies.
 */
public final class CourseRegistrationTest {

    /**
     * Minimal test stub implementing ONLY Registerable & PrerequisiteCheckable (no Lab or Research baggage!).
     */
    private static final class StubCourse implements Registerable, PrerequisiteCheckable {
        private int enrolled = 0;

        @Override public String getCourseCode() { return "STUB-101"; }
        @Override public String getTitle() { return "Stub Course"; }
        @Override public int getMaxSeats() { return 1; }
        @Override public int getEnrolledCount() { return enrolled; }
        @Override public boolean hasAvailableSeat() { return enrolled < 1; }
        @Override public void enrollStudent(String studentId) { enrolled++; }
        @Override public void dropStudent(String studentId) { enrolled--; }
        @Override public List<String> getRequiredPrerequisites() { return List.of("CS100"); }
        @Override public boolean satisfiesPrerequisites(Set<String> completed) { return completed.contains("CS100"); }
    }

    public static void main(String[] args) {
        CourseRegistrationService service = new CourseRegistrationService();

        // 1. ISP test using lightweight StubCourse:
        StubCourse stub = new StubCourse();
        service.registerStudent(stub, "2520030111", Set.of("CS100"));
        if (stub.getEnrolledCount() != 1) {
            throw new AssertionError("StubCourse enrollment failed.");
        }
        System.out.println("[PASS] ISP lightweight unit test passed with minimal StubCourse.");

        // 2. Sealed hierarchy + exhaustive switch test:
        List<Course> catalog = List.of(
                new RegularCourse("25CS2205E", "Advanced OOP", 4, 60, List.of("CS101"), true),
                new LabCourse("25CS2205L", "AOOP Lab", 2, 30, List.of("CS101"), "LAB-302", true),
                new ElectiveCourse("25CS3101", "Cloud Native Java", 3, 40, List.of("25CS2205E"), "Systems"),
                new ResearchCourse("25CS4999", "Honors Thesis", 6, 5, List.of("25CS2205E"), "Dr. Rao", "Software Architecture")
        );

        for (Course c : catalog) {
            String policy = service.describeRegistrationPolicy(c);
            System.out.println("  Policy -> " + policy);
            if (c instanceof Assessable assessable) {
                double score = assessable.computeWeightedScore(85, 90);
                System.out.println("    Weighted score (85, 90) = " + score);
            }
        }

        // 3. Prerequisite rejection test:
        boolean rejected = false;
        try {
            service.registerStudent(catalog.get(2), "2520030111", Set.of("CS101"));
        } catch (IllegalStateException expected) {
            rejected = true;
        }
        if (!rejected) {
            throw new AssertionError("Expected prerequisite check failure.");
        }
        System.out.println("[PASS] Sealed hierarchy, role interfaces, and prerequisite enforcement passed!");
    }
}
