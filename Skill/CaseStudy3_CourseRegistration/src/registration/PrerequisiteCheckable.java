package registration;

import java.util.List;
import java.util.Set;

/**
 * Role interface for verifying whether a student has completed prerequisite courses.
 */
public interface PrerequisiteCheckable {
    List<String> getRequiredPrerequisites();
    boolean satisfiesPrerequisites(Set<String> completedCourseCodes);
}
