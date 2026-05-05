package oopProject.models.users;

import oopProject.exceptions.AcademicException;


public interface ICourseEnrollable {

    
    void enrollCourse(String courseCode) throws AcademicException;

    
    void dropCourse(String courseCode) throws AcademicException;

    
    void enrollCourseWithCredits(String courseCode, int credits) throws AcademicException;

    
    boolean isEnrolledIn(String courseCode);

    
    int getCurrentSemesterCredits();
}
