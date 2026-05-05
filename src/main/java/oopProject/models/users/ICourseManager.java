package oopProject.models.users;

import oopProject.exceptions.AcademicException;
import java.util.List;


public interface ICourseManager {

    
    void createCourse(String courseCode, String name, int credits) throws AcademicException;

    
    void assignTeacher(String teacherId, String courseCode) throws AcademicException;

    /**
     * Returns a read-only list of all active course codes.
     */
    List<String> listAllCourses();
}
