package com.hit.dao;

import java.io.Serializable;
import java.util.List;

public interface IDao<ID, T extends Serializable> {

    // Save to a file
    boolean save(T entity);

    // Find by ID
    T find(ID id);

    // Delete by ID
    boolean delete(ID id);

    // Update in a file
    boolean update(T entity);

    // Get all from a file
    List<T> getAll();
}