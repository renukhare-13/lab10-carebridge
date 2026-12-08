package com.carebridge.dao;

import com.carebridge.exception.DataAccessException;

import java.util.List;

/** Standard CRUD contract every DAO implements (Create, Read, Update, Delete). */
public interface GenericDAO<T> {

    int create(T entity) throws DataAccessException;

    T findById(int id) throws DataAccessException;

    List<T> findAll() throws DataAccessException;

    void update(T entity) throws DataAccessException;

    void delete(int id) throws DataAccessException;
}
