package oopProject.db;

import oopProject.models.users.User;

import java.util.List;
import java.util.Optional;


public interface IUserRepository {

    /** Inserts or replaces the user record (upsert semantics). */
    void save(User user);

    /** Bulk upsert — more efficient than looping {@code save()}. */
    void saveAll(List<User> users);

    /** Looks up a user by their unique ID. Returns empty if not found (active or not). */
    Optional<User> findById(String id);

    /** Returns ALL records including soft-deleted ones (for audit/log purposes). */
    List<User> findAll();

    
    List<User> findAllActive();

    
    void softDelete(String id);

    
    void persist();

    
    void load();
}
