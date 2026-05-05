package oopProject.services;

import oopProject.db.Database;
import oopProject.exceptions.AcademicException;
import oopProject.models.academic.Course;
import oopProject.models.academic.Grade;
import oopProject.models.complaint.Complaint;
import oopProject.models.research.IResearcher;
import oopProject.models.users.*;
import oopProject.utils.Logger;

import java.util.List;
import java.util.Optional;


public class AcademicFacade {

    private final Database          db;
    private final UniversityJournal journal;
    private final Logger            logger = Logger.getInstance();

    public AcademicFacade(Database db, UniversityJournal journal) {
        this.db      = db;
        this.journal = journal;
    }

    // Authentication
    public User login(String id, String password) throws AcademicException {
        User user = findActiveOrThrow(id);
        if (!user.checkPassword(password)) {
            throw new AcademicException("Invalid password", "ERR_INVALID_PASSWORD");
        }
        logger.info("User " + id + " logged in successfully");
        return user;
    }
    public void submitPartialGrade(String teacherId, String studentId, String courseCode, int type, double score)
            throws AcademicException {

        // 1. Validate Teacher
        User teacherRaw = findActiveOrThrow(teacherId);
        if (!(teacherRaw instanceof IGradeSubmitter submitter)) {
            throw new AcademicException("User " + teacherId + " is not authorized to submit grades", "ERR_NOT_TEACHER");
        }

        // 2. Validate Student
        User studentRaw = findActiveOrThrow(studentId);
        if (!(studentRaw instanceof IGradeReceiver receiver)) {
            throw new AcademicException("User " + studentId + " is not a student", "ERR_NOT_STUDENT");
        }
        if (!(studentRaw instanceof ICourseEnrollable enrollable) || !enrollable.isEnrolledIn(courseCode)) {
            throw new AcademicException("Student " + studentId + " is not enrolled in [" + courseCode + "].", "ERR_NOT_ENROLLED_IN_COURSE");
        }

        // 3. Validate Course
        if (db.findCourse(courseCode).isEmpty()) {
            throw new AcademicException("Course " + courseCode + " does not exist", "ERR_COURSE_NOT_FOUND");
        }

        // 4. Overwrite check
        if (submitter.hasGrade(studentId, courseCode, type)) {
            String gradeName = type == 1 ? "Att1" : type == 2 ? "Att2" : "FinalExam";
            String msg = String.format("⚠️ Grade Overwrite Alert: Teacher %s modified %s for student %s in course %s",
                teacherRaw.getFullName(), gradeName, studentRaw.getFullName(), courseCode);
            logger.warn(msg);
            journal.notifyObservers(msg); // Notify everyone (managers included)
        }

        // 5. Submit partial
        if (type == 1) submitter.submitAtt1(studentId, courseCode, score);
        else if (type == 2) submitter.submitAtt2(studentId, courseCode, score);
        else if (type == 3) submitter.submitFinalExam(studentId, courseCode, score);

        db.saveUser(teacherRaw);

        // 6. Attempt to build final Grade
        try {
            Grade grade = submitter.buildGrade(studentId, courseCode);
            receiver.recordGrade(grade);
            db.saveUser(studentRaw);
            
            String result = grade.isRetake()
                ? "F (Retake)" : grade.getLetterGrade() + " (" + grade.getTotal() + ")";
            String msg = "Grade for " + studentRaw.getFullName() + " in [" + courseCode + "]: " + result;
            logger.info(msg);
            journal.notifyObservers("📝 " + msg);
        } catch (AcademicException e) {
            // Incomplete grade, stays in Teacher's pendingScores. Fine.
        }

        db.commit();
    }

    // Transcript
    
    public void generateTranscript(String studentId) throws AcademicException {
        User raw = findActiveOrThrow(studentId);
        if (!(raw instanceof IGradeViewer viewer)) {
            throw new AcademicException(
                "User " + studentId + " has no transcript", "ERR_NOT_STUDENT");
        }
        viewer.viewTranscript();
    }

    // Course management helpers (used by Main seeding + Manager state)
    public void registerStudentForCourse(String studentId, String courseCode) throws AcademicException {
        User userRaw = findActiveOrThrow(studentId);
        if (!(userRaw instanceof ICourseEnrollable enrollable)) {
            throw new AcademicException("User " + studentId + " is not a student", "ERR_NOT_STUDENT");
        }
        Course course = findCourseOrThrow(courseCode);
        enrollable.enrollCourseWithCredits(course.getCourseCode(), course.getCredits());
        db.saveUser(userRaw);
        db.commit();
        logger.info("Student " + studentId + " registered for course " + courseCode);
    }

    public void dropStudentFromCourse(String studentId, String courseCode)
            throws AcademicException {
        User userRaw = findActiveOrThrow(studentId);
        if (!(userRaw instanceof ICourseEnrollable enrollable)) {
            throw new AcademicException("User " + studentId + " is not a student", "ERR_NOT_STUDENT");
        }
        enrollable.dropCourse(courseCode);
        db.saveUser(userRaw);
        db.commit();
        logger.info("Student " + studentId + " dropped course " + courseCode);
    }

    public void saveCourse(Course course) {
        db.saveCourse(course);
    }

    public Optional<Course> findCourse(String courseCode) {
        return db.findCourse(courseCode);
    }

    public List<Course> listCourses() {
        return db.getAllCourses();
    }

    /**
     * Lists all courses assigned to a teacher (used by TeacherMenuState).
     */
    public void showTeacherCourses(String teacherId) throws AcademicException {
        User raw = findActiveOrThrow(teacherId);
        if (!(raw instanceof ICourseInstructor instructor)) {
            throw new AcademicException("User " + teacherId + " is not a teacher", "ERR_NOT_TEACHER");
        }
        instructor.viewMyCourses();
    }

    /**
     * Lists all students enrolled in a course (delegates to Teacher's view).
     */
    public void showEnrolledStudents(String teacherId, String courseCode)
            throws AcademicException {
        User raw = findActiveOrThrow(teacherId);
        if (!(raw instanceof ICourseInstructor instructor)) {
            throw new AcademicException("User " + teacherId + " is not a teacher", "ERR_NOT_TEACHER");
        }
        instructor.viewEnrolledStudents(courseCode);
        // Print actual enrolled students from DB
        System.out.println("  Students enrolled in " + courseCode + ":");
        db.getActiveUsers().stream()
            .filter(u -> u instanceof Student s && s.getEnrolledCourses().containsKey(courseCode))
            .forEach(u -> System.out.println("    - " + u.getFullName() + " [" + u.getId() + "]"));
    }

    /** Saves a user (used by Main seeding and manager operations). */
    public void saveUser(User user) {
        db.saveUser(user);
    }

    /** Finds any active user by ID. */
    public Optional<User> findUser(String id) {
        return db.findUser(id);
    }

    /** Returns all ACTIVE users. */
    public List<User> listActiveUsers() {
        return db.getActiveUsers();
    }

    /** Returns ALL users including inactive (Admin-only view). */
    public List<User> listAllUsers() {
        return db.getAllUsers();
    }

    // Admin operations
    /** Admin resets another user's password. Requires IUserManageable clearance. */
    public void adminResetPassword(String adminId, String targetId, String newPassword)
            throws AcademicException {
        User adminUser = findAnyOrThrow(adminId);
        if (!(adminUser instanceof IUserManageable manageable)) {
            throw new AcademicException("Not authorised: admin-level required", "ERR_NOT_ADMIN");
        }
        User target = findAnyOrThrow(targetId);
        target.forceSetPassword(newPassword);
        db.saveUser(target);
        db.commit();
        manageable.logAdminAction("Reset password for " + targetId);
        logger.info("[Admin] " + adminId + " reset password for " + targetId);
    }

    /** Admin updates user info. Requires IUserManageable clearance. */
    public void adminUpdateUserInfo(String adminId, String targetId, String fn, String ln, String email)
            throws AcademicException {
        User adminUser = findAnyOrThrow(adminId);
        if (!(adminUser instanceof IUserManageable manageable)) {
            throw new AcademicException("Not authorised: admin-level required", "ERR_NOT_ADMIN");
        }
        User target = findAnyOrThrow(targetId);
        target.updateInfo(fn, ln, email);
        db.saveUser(target);
        db.commit();
        manageable.logAdminAction("Updated user info for " + targetId);
        logger.info("[Admin] " + adminId + " updated info for " + targetId);
    }

    /** Admin toggles active/inactive status for any user. */
    public void adminToggleActivation(String adminId, String targetId)
            throws AcademicException {
        User adminUser = findAnyOrThrow(adminId);
        if (!(adminUser instanceof IUserManageable manageable)) {
            throw new AcademicException("Not authorised: admin-level required", "ERR_NOT_ADMIN");
        }
        User target = findAnyOrThrow(targetId);
        if (target.isActive()) {
            target.deactivate();
            manageable.logAdminAction("Deactivated user " + targetId);
        } else {
            target.reactivate();
            manageable.logAdminAction("Reactivated user " + targetId);
        }
        db.saveUser(target);
        db.commit();
    }

    /** Admin publishes a journal announcement (no H-Index restriction). */
    public void adminPublishNews(String adminId, String text) throws AcademicException {
        User adminUser = findAnyOrThrow(adminId);
        if (!(adminUser instanceof IUserManageable)) {
            throw new AcademicException("Not authorised", "ERR_NOT_ADMIN");
        }
        journal.notifyObservers("📢 [ADMIN " + adminUser.getFullName() + "]: " + text);
        logger.info("[Admin] " + adminId + " published announcement");
    }

    // Manager / Dean course operations
    /** Manager or Dean creates a course. */
    public void managerCreateCourse(String managerId, String code,
                                    String name, int credits, String semester)
            throws AcademicException {
        User managerUser = findActiveOrThrow(managerId);
        if (!(managerUser instanceof ICourseManager cm)) {
            throw new AcademicException("Not authorised: manager-level required", "ERR_NOT_MANAGER");
        }
        cm.createCourse(code, name, credits);   // validates in Manager
        Course course = new Course(code, name, credits, semester);
        db.saveCourse(course);
        db.commit();
        logger.info("[Manager] " + managerId + " created course " + code);
        journal.notifyObservers("📋 New course: [" + code + "] " + name + " (" + credits + " cr)");
    }

    /** Manager or Dean edits a course. */
    public void managerEditCourse(String managerId, String code, String newName, String newDesc, int newCredits, String newSemester)
            throws AcademicException {
        User managerUser = findActiveOrThrow(managerId);
        if (!(managerUser instanceof ICourseManager)) {
            throw new AcademicException("Not authorised: manager-level required", "ERR_NOT_MANAGER");
        }
        Course course = db.findCourse(code).orElseThrow(() -> new AcademicException("Course not found: " + code, "ERR_COURSE_NOT_FOUND"));
        
        if (newName != null && !newName.isBlank()) course.setName(newName);
        if (newDesc != null) course.setDescription(newDesc);
        if (newCredits > 0) course.setCredits(newCredits);
        if (newSemester != null && !newSemester.isBlank()) course.setSemester(newSemester);
        
        db.saveCourse(course);
        db.commit();
        logger.info("[Manager] " + managerId + " edited course " + code);
    }

    /** Manager or Dean assigns a teacher to a course. */
    public void managerAssignTeacher(String managerId, String teacherId, String courseCode)
            throws AcademicException {
        User managerUser = findActiveOrThrow(managerId);
        if (!(managerUser instanceof ICourseManager cm)) {
            throw new AcademicException("Not authorised: manager-level required", "ERR_NOT_MANAGER");
        }
        User teacherUser = findActiveOrThrow(teacherId);
        if (!(teacherUser instanceof Teacher teacher)) {
            throw new AcademicException("User " + teacherId + " is not a Teacher", "ERR_NOT_TEACHER");
        }
        findCourseOrThrow(courseCode);   // ensures course exists
        cm.assignTeacher(teacherId, courseCode);
        teacher.assignCourse(courseCode);
        db.saveUser(teacherUser);
        db.commit();
        logger.info("[Manager] " + managerId + " assigned " + teacherId + " to " + courseCode);
    }

    // Dean report
    /** Computes faculty statistics and delegates display to the Dean entity. */
    public void printDeanReport(Dean dean) throws AcademicException {
        List<User> all     = db.getActiveUsers();
        long students      = all.stream().filter(u -> u instanceof Student).count();
        long teachers      = all.stream().filter(u -> u instanceof Teacher).count();
        List<Course> courses = db.getAllCourses();

        // Average GPA across all students who have grades
        double avgGpa = all.stream()
            .filter(u -> u instanceof Student)
            .mapToDouble(u -> ((Student) u).getGPA())
            .average()
            .orElse(0.0);

        dean.printFacultyReport((int) students, avgGpa, courses.size(), (int) teachers);
    }

    // Research — H-Index enforced news publishing
    
    public void publishJournalNews(String userId, String text) throws AcademicException {
        User user = findActiveOrThrow(userId);
        if (user instanceof IResearcher researcher) {
            int h = researcher.calculateHIndex();
            if (h < 3) {
                throw new AcademicException(
                    String.format("КБТУ: H-Index=%d < 3 — you must have at least 3 H-Index " +
                                  "to publish to the journal. Publish more cited papers first.", h),
                    "ERR_LOW_H_INDEX");
            }
        }
        journal.notifyObservers("📰 [" + user.getFullName() + "]: " + text);
        logger.info("[Journal] " + userId + " published: " + text);
    }

    // Complaint system
    /** Submits a new complaint from any user. Returns the complaint ID. */
    public String submitComplaint(String authorId, String description) throws AcademicException {
        findActiveOrThrow(authorId);   // validate user exists
        if (description == null || description.isBlank()) {
            throw new AcademicException("Complaint description must not be blank", "ERR_BLANK_COMPLAINT");
        }
        Complaint c = new Complaint(authorId, description);
        db.saveComplaint(c);
        db.commit();
        logger.info("[Complaint] " + authorId + " submitted " + c.getId());
        return c.getId();
    }

    /** TechSupport resolves a complaint. */
    public void resolveComplaint(String techId, String complaintId, String resolution)
            throws AcademicException {
        User tech = findActiveOrThrow(techId);
        if (!(tech instanceof IComplaintHandler)) {
            throw new AcademicException("Not authorised: tech-support role required", "ERR_NOT_TECH");
        }
        Complaint c = db.findComplaint(complaintId).orElseThrow(() ->
            new AcademicException("Complaint not found: " + complaintId, "ERR_COMPLAINT_NOT_FOUND"));
        c.resolve(techId, resolution);
        db.saveComplaint(c);
        db.commit();
        logger.info("[Complaint] " + techId + " resolved " + complaintId);
    }

    /** TechSupport rejects a complaint. */
    public void rejectComplaint(String techId, String complaintId, String reason)
            throws AcademicException {
        User tech = findActiveOrThrow(techId);
        if (!(tech instanceof IComplaintHandler)) {
            throw new AcademicException("Not authorised: tech-support role required", "ERR_NOT_TECH");
        }
        Complaint c = db.findComplaint(complaintId).orElseThrow(() ->
            new AcademicException("Complaint not found: " + complaintId, "ERR_COMPLAINT_NOT_FOUND"));
        c.reject(techId, reason);
        db.saveComplaint(c);
        db.commit();
        logger.info("[Complaint] " + techId + " rejected " + complaintId);
    }

    /** Returns all open (unresolved) complaints. */
    public List<Complaint> getOpenComplaints() {
        return db.getOpenComplaints();
    }

    // Graduate student operations
    /** Sets a dissertation supervisor for a graduate student. */
    public void setDissertationSupervisor(String graduateId, String supervisorId)
            throws AcademicException {
        User gradUser = findActiveOrThrow(graduateId);
        if (!(gradUser instanceof GraduateStudent gs)) {
            throw new AcademicException("User is not a graduate student", "ERR_NOT_GRADUATE");
        }
        findActiveOrThrow(supervisorId);  // must be a valid user
        gs.setSupervisorId(supervisorId);
        db.saveUser(gradUser);
        db.commit();
        logger.info("[Graduate] " + graduateId + " supervisor set to " + supervisorId);
    }


    // Private guard helpers
    private User findActiveOrThrow(String id) throws AcademicException {
        Optional<User> opt = db.findUser(id);
        if (opt.isEmpty()) {
            throw new AcademicException("User not found: " + id, "ERR_USER_NOT_FOUND");
        }
        User u = opt.get();
        if (!u.isActive()) {
            throw new AcademicException("Account deactivated: " + id, "ERR_INACTIVE");
        }
        return u;
    }

    private User findAnyOrThrow(String id) throws AcademicException {
        return db.findUser(id).orElseThrow(() ->
            new AcademicException("User not found: " + id, "ERR_USER_NOT_FOUND"));
    }

    private Course findCourseOrThrow(String code) throws AcademicException {
        return db.findCourse(code).orElseThrow(() ->
            new AcademicException("Course not found: " + code, "ERR_COURSE_NOT_FOUND"));
    }
}
