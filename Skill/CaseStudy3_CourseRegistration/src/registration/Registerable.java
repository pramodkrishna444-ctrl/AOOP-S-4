package registration;

/**
 * Role interface for entities that support student seat registration and dropping.
 */
public interface Registerable {
    String getCourseCode();
    String getTitle();
    int getMaxSeats();
    int getEnrolledCount();
    boolean hasAvailableSeat();
    void enrollStudent(String studentId);
    void dropStudent(String studentId);
}
