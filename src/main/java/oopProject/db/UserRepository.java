package oopProject.db;

import oopProject.exceptions.SystemException;
import oopProject.models.users.User;
import oopProject.utils.Logger;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;


class UserRepository implements IUserRepository {

    private final String filePath;

    
    private final Map<String, User> cache;

    private final Logger logger = Logger.getInstance();

    UserRepository(String filePath) {
        this.filePath = filePath;
        this.cache    = new LinkedHashMap<>();
    }

    @Override
    public void save(User user) {
        Objects.requireNonNull(user, "Cannot save null user");
        cache.put(user.getId(), user);
        logger.info("UserRepository.save: " + user.getId() + " [" + user.getRole() + "]");
    }

    @Override
    public void saveAll(List<User> users) {
        Objects.requireNonNull(users, "User list must not be null");
        users.forEach(u -> cache.put(u.getId(), u));
        logger.info("UserRepository.saveAll: " + users.size() + " records");
    }

    @Override
    public Optional<User> findById(String id) {
        return Optional.ofNullable(cache.get(id));
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(cache.values());
    }

    @Override
    public List<User> findAllActive() {
        return cache.values().stream()
            .filter(User::isActive)
            .collect(Collectors.toList());
    }

    @Override
    public void softDelete(String id) {
        User user = cache.get(id);
        if (user == null) {
            logger.warn("UserRepository.softDelete: user not found — " + id);
            return;
        }
        user.deactivate();   // Soft Delete: flag only, data retained
        logger.info("UserRepository.softDelete: user " + id + " deactivated");
    }

    @Override
    @SuppressWarnings("unchecked")
    public void load() {
        File file = new File(filePath);
        if (!file.exists()) {
            logger.info("UserRepository.load: no file at '" + filePath + "' — starting fresh");
            return;
        }
        try (ObjectInputStream ois =
                new ObjectInputStream(new BufferedInputStream(new FileInputStream(file)))) {

            Map<String, User> loaded = (Map<String, User>) ois.readObject();
            cache.clear();
            cache.putAll(loaded);
            logger.info("UserRepository.load: " + cache.size() + " records from " + filePath);

        } catch (IOException | ClassNotFoundException e) {
            throw new SystemException(
                "Failed to load users from '" + filePath + "': " + e.getMessage(),
                "ERR_LOAD_FAILED", e);
        }
    }

    @Override
    public void persist() {
        File file = new File(filePath);
        file.getParentFile().mkdirs();

        try (ObjectOutputStream oos =
                new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(file)))) {

            oos.writeObject(new LinkedHashMap<>(cache));
            logger.info("UserRepository.persist: " + cache.size() + " records → " + filePath);

        } catch (IOException e) {
            throw new SystemException(
                "Failed to persist users to '" + filePath + "': " + e.getMessage(),
                "ERR_PERSIST_FAILED", e);
        }
    }
}
