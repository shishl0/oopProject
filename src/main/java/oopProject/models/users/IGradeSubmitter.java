package oopProject.models.users;

import oopProject.exceptions.AcademicException;


public interface IGradeSubmitter {

    
    void submitAtt1(String studentId, String courseCode, double score) throws AcademicException;

    
    void submitAtt2(String studentId, String courseCode, double score) throws AcademicException;

    
    void submitFinalExam(String studentId, String courseCode, double score) throws AcademicException;

    /** Checks if a partial grade type (1=att1, 2=att2, 3=final) is already set. */
    boolean hasGrade(String studentId, String courseCode, int type);

    /** Builds the final Grade object if all parts are present. */
    oopProject.models.academic.Grade buildGrade(String studentId, String courseCode) throws AcademicException;
}
