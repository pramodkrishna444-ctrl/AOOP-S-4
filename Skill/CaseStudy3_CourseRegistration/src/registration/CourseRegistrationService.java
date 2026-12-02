package registration;

import java.util.Set;

/**
 * Demonstrates ISP + Sealed Class pattern matching:
 * <ul>
 *   <li>{@link #registerStudent(Registerable, PrerequisiteCheckable, String, Set)} depends ONLY on
 *       small role interfaces (making unit testing effortless without lab/research mocks).</li>
 *   <li>{@link #describeRegistrationPolicy(Course)} uses exhaustive {@code switch} pattern matching
 *       guaranteed by the sealed {@link Course} hierarchy.</li>
 * </ul>
 */
public final class CourseRegistrationService {

    public <T extends Registerable & PrerequisiteCheckable> void registerStudent(
            T course, String studentId, Set<String> completedCourses) {
        if (!course.satisfiesPrerequisites(completedCourses)) {
            throw new IllegalStateException(
                    "Student " + studentId + " lacks prerequisites for " + course.getCourseCode());
        }
        if (!course.hasAvailableSeat()) {
            throw new IllegalStateException("No seats available in " + course.getCourseCode());
        }
        course.enrollStudent(studentId);
    }

    /**
     * Exhaustive pattern-matching switch over the sealed {@link Course} hierarchy.
     * No {@code default} branch is needed because the compiler verifies all 4 permitted subtypes.
     */
    public String describeRegistrationPolicy(Course course) {
        return switch (course) {
            case RegularCourse rc -> rc.getCourseCode()
                    + " [Regular, core=" + rc.isCoreRequirement() + ", grading=" + rc.getAssessmentBreakdown() + "]";
            case LabCourse lc -> lc.getCourseCode()
                    + " [Lab in " + lc.getLabRoom() + ", safetyRequired=" + lc.isSafetyTrainingRequired() + "]";
            case ElectiveCourse ec -> ec.getCourseCode()
                    + " [Elective Track=" + ec.getSpecializationTrack() + "]";
            case ResearchCourse res -> res.getCourseCode()
                    + " [Research Advisor=" + res.getFacultyAdvisor() + ", domain=" + res.getResearchDomain() + "]";
        };
    }
}
