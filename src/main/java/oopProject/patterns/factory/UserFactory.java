package oopProject.patterns.factory;

import oopProject.exceptions.SystemException;
import oopProject.models.research.ResearchDegree;
import oopProject.models.users.*;
import oopProject.utils.Validator;


public final class UserFactory {

    // Volatile in-process counter per role (resets on restart by design at this scope)
    private static volatile int studentCounter         = 1;
    private static volatile int graduateStudentCounter = 1;
    private static volatile int teacherCounter         = 1;
    private static volatile int managerCounter         = 1;
    private static volatile int adminCounter           = 1;
    private static volatile int deanCounter            = 1;
    private static volatile int techSupportCounter     = 1;

    /** Not instantiable. */
    private UserFactory() {
        throw new UnsupportedOperationException("UserFactory is a static factory class");
    }

    
    public static Student createStudent(String id,
                                        String firstName,
                                        String lastName,
                                        String email,
                                        String password,
                                        int year,
                                        String major) {
        String resolvedId = resolveId(id, Validator.ROLE_STUDENT, studentCounter++);
        ensureRoleCode(resolvedId, Validator.ROLE_STUDENT);
        return new Student(resolvedId, firstName, lastName, email, password, year, major);
    }

    
    public static Teacher createTeacher(String id,
                                        String firstName,
                                        String lastName,
                                        String email,
                                        String password,
                                        String title,
                                        String department) {
        String resolvedId = resolveId(id, Validator.ROLE_TEACHER, teacherCounter++);
        ensureRoleCode(resolvedId, Validator.ROLE_TEACHER);
        return new Teacher(resolvedId, firstName, lastName, email, password, title, department);
    }

    
    public static Manager createManager(String id,
                                        String firstName,
                                        String lastName,
                                        String email,
                                        String password,
                                        String faculty) {
        String resolvedId = resolveId(id, Validator.ROLE_MANAGER, managerCounter++);
        ensureRoleCode(resolvedId, Validator.ROLE_MANAGER);
        return new Manager(resolvedId, firstName, lastName, email, password, faculty);
    }

    
    private static String resolveId(String id, String roleCode, int counter) {
        if (id != null) return id;
        int year = java.time.LocalDate.now().getYear() % 100; // last 2 digits
        return String.format("%02d%s%06d", year, roleCode, counter);
    }

    
    public static Admin createAdmin(String id,
                                    String firstName,
                                    String lastName,
                                    String email,
                                    String password,
                                    String adminLevel) {
        String resolvedId = resolveId(id, Validator.ROLE_ADMIN, adminCounter++);
        ensureRoleCode(resolvedId, Validator.ROLE_ADMIN);
        return new Admin(resolvedId, firstName, lastName, email, password, adminLevel);
    }

    
    public static GraduateStudent createGraduateStudent(String id,
                                                         String firstName,
                                                         String lastName,
                                                         String email,
                                                         String password,
                                                         int year,
                                                         String major,
                                                         ResearchDegree degree) {
        String resolvedId = resolveId(id, Validator.ROLE_GRADUATE_STUDENT, graduateStudentCounter++);
        ensureRoleCode(resolvedId, Validator.ROLE_GRADUATE_STUDENT);
        return new GraduateStudent(resolvedId, firstName, lastName, email, password, year, major, degree);
    }

    
    public static TechSupportSpecialist createTechSupport(String id,
                                                           String firstName,
                                                           String lastName,
                                                           String email,
                                                           String password,
                                                           String department) {
        String resolvedId = resolveId(id, Validator.ROLE_TECH_SUPPORT, techSupportCounter++);
        ensureRoleCode(resolvedId, Validator.ROLE_TECH_SUPPORT);
        return new TechSupportSpecialist(resolvedId, firstName, lastName, email, password, department);
    }

    
    public static Dean createDean(String id,
                                  String firstName,
                                  String lastName,
                                  String email,
                                  String password,
                                  String faculty,
                                  String title) {
        String resolvedId = resolveId(id, Validator.ROLE_DEAN, deanCounter++);
        ensureRoleCode(resolvedId, Validator.ROLE_DEAN);
        return new Dean(resolvedId, firstName, lastName, email, password, faculty, title);
    }

    
    private static void ensureRoleCode(String id, String expectedCode) {
        if (id.length() < 4) {
            throw new SystemException(
                "ID too short to contain role code: " + id, "ERR_INVALID_ID");
        }
        String embedded = id.substring(2, 4).toUpperCase();
        if (!embedded.equals(expectedCode)) {
            throw new SystemException(
                String.format("ID '%s' has role code '%s' but expected '%s'",
                    id, embedded, expectedCode),
                "ERR_WRONG_ROLE_CODE");
        }
    }
}
