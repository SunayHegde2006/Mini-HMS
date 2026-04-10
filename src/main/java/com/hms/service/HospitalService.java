package com.hms.service;

import java.util.List;
import java.util.Optional;

/**
 * Generic CRUD interface for hospital services.
 * Demonstrates: Generics with bounded type usage, Optional for safe lookups.
 *
 * @param <T> the entity type this service manages
 */
public interface HospitalService<T> {

    /** Add a new entity */
    void add(T entity);

    /** Update an existing entity by ID */
    void update(String id, T entity);

    /** Remove an entity by ID */
    boolean remove(String id);

    /** Find an entity by ID, returning Optional */
    Optional<T> findById(String id);

    /** Return all entities */
    List<T> getAll();
}
