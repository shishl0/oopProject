package oopProject.models.users;


public interface ICourseInstructor {

    /**
     * Prints the list of courses this teacher is currently assigned to.
     */
    void viewMyCourses();

    
    void viewEnrolledStudents(String courseCode);
}
