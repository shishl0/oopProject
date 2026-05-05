package oopProject.db;

import oopProject.models.academic.Course;
import oopProject.models.complaint.Complaint;
import oopProject.models.complaint.ComplaintStatus;
import oopProject.models.users.User;
import oopProject.utils.Logger;

import java.io.*;
import java.util.*;


public final class Database {

    private static final String DATA_DIR        = "data/";
    private static final String USERS_FILE       = DATA_DIR + "users.dat";
    private static final String COURSES_FILE     = DATA_DIR + "courses.dat";
    private static final String COMPLAINTS_FILE  = DATA_DIR + "complaints.dat";

    private final IUserRepository userRepository;
    private final Map<String, Course>     courses;
    private final Map<String, Complaint>  complaints;

    /** Loaded lazily on first call to {@code getInstance()}. JVM ensures single init. */
    private static final class Holder {
        private static final Database INSTANCE = new Database();
    }

    /** Private constructor — called once by the JVM through {@code Holder}. */
    private Database() {
        userRepository = new UserRepository(USERS_FILE);
        userRepository.load();
        courses    = new LinkedHashMap<>();
        complaints = new LinkedHashMap<>();
        loadCourses();
        loadComplaints();
        Logger.getInstance().info("Database initialised — data dir: " + DATA_DIR);
    }

    public static Database getInstance() {
        return Holder.INSTANCE;
    }

    
    public void saveUser(User user) {
        userRepository.save(user);
    }

    
    public Optional<User> findUser(String id) {
        return userRepository.findById(id);
    }

    /** Returns all records (including soft-deleted) — for admin audit views. */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    
    public List<User> getActiveUsers() {
        return userRepository.findAllActive();
    }

    
    public void softDeleteUser(String id) {
        userRepository.softDelete(id);
    }

    
    public void commit() {
        userRepository.persist();
        saveCourses();
        saveComplaints();
        Logger.getInstance().info("Database.commit: all changes flushed to disk.");
    }

    public void reload() {
        userRepository.load();
        loadCourses();
        loadComplaints();
        Logger.getInstance().info("Database.reload: in-memory state replaced from disk.");
    }

    public void saveComplaint(Complaint c) {
        complaints.put(c.getId(), c);
    }

    public Optional<Complaint> findComplaint(String id) {
        return Optional.ofNullable(complaints.get(id));
    }

    public List<Complaint> getAllComplaints() {
        return new ArrayList<>(complaints.values());
    }

    public List<Complaint> getOpenComplaints() {
        return complaints.values().stream()
            .filter(c -> c.getStatus() == ComplaintStatus.OPEN)
            .toList();
    }

    public void saveCourse(Course course) {
        courses.put(course.getCourseCode(), course);
    }

    public Optional<Course> findCourse(String code) {
        return Optional.ofNullable(courses.get(code));
    }

    public List<Course> getAllCourses() {
        return new ArrayList<>(courses.values());
    }

    @SuppressWarnings("unchecked")
    private void loadCourses() {
        File f = new File(COURSES_FILE);
        if (!f.exists()) return;
        try (ObjectInputStream ois =
                new ObjectInputStream(new BufferedInputStream(new FileInputStream(f)))) {
            courses.clear();
            courses.putAll((Map<String, Course>) ois.readObject());
            Logger.getInstance().info("Database: loaded " + courses.size() + " courses");
        } catch (IOException | ClassNotFoundException e) {
            Logger.getInstance().error("Failed to load courses: " + e.getMessage());
        }
    }

    private void saveCourses() {
        File f = new File(COURSES_FILE);
        f.getParentFile().mkdirs();
        try (ObjectOutputStream oos =
                new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(f)))) {
            oos.writeObject(new LinkedHashMap<>(courses));
        } catch (IOException e) {
            Logger.getInstance().error("Failed to save courses: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void loadComplaints() {
        File f = new File(COMPLAINTS_FILE);
        if (!f.exists()) return;
        try (ObjectInputStream ois =
                new ObjectInputStream(new BufferedInputStream(new FileInputStream(f)))) {
            complaints.clear();
            complaints.putAll((Map<String, Complaint>) ois.readObject());
            Logger.getInstance().info("Database: loaded " + complaints.size() + " complaints");
        } catch (IOException | ClassNotFoundException e) {
            Logger.getInstance().error("Failed to load complaints: " + e.getMessage());
        }
    }

    private void saveComplaints() {
        File f = new File(COMPLAINTS_FILE);
        f.getParentFile().mkdirs();
        try (ObjectOutputStream oos =
                new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(f)))) {
            oos.writeObject(new LinkedHashMap<>(complaints));
        } catch (IOException e) {
            Logger.getInstance().error("Failed to save complaints: " + e.getMessage());
        }
    }
}
