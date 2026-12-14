package com.xadmin.usermanagement.dao;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.xadmin.usermanagement.model.User;

/**
 * Mesmos métodos do {@link UserDAO}, mas com os dados em memória em vez de MySQL.
 * Serve para correr as telas do professor sem base de dados; os dados perdem-se ao reiniciar o Tomcat.
 */
public class UserDAOSimulado extends UserDAO {

    private final List<User> users = new ArrayList<>();
    private int proximoId = 1;

    public UserDAOSimulado() {
        insertUser(new User("Adriano Tchiloya", "adriano.tchiloya@isptec.co.ao", "Angola"));
        insertUser(new User("Maria Fernandes", "maria.fernandes@isptec.co.ao", "Angola"));
        insertUser(new User("Paulo Quintas", "paulo.quintas@isptec.co.ao", "Moçambique"));
    }

    @Override
    public synchronized void insertUser(User user) {
        users.add(new User(proximoId++, user.getName(), user.getEmail(), user.getCountry()));
    }

    @Override
    public synchronized User selectUser(int id) {
        for (User u : users) {
            if (u.getId() == id) {
                return new User(u.getId(), u.getName(), u.getEmail(), u.getCountry());
            }
        }
        return null;
    }

    @Override
    public synchronized List<User> selectAllUsers() {
        List<User> copia = new ArrayList<>();
        for (User u : users) {
            copia.add(new User(u.getId(), u.getName(), u.getEmail(), u.getCountry()));
        }
        return copia;
    }

    @Override
    public synchronized boolean deleteUser(int id) {
        for (Iterator<User> it = users.iterator(); it.hasNext();) {
            if (it.next().getId() == id) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    @Override
    public synchronized boolean updateUser(User user) {
        for (User u : users) {
            if (u.getId() == user.getId()) {
                u.setName(user.getName());
                u.setEmail(user.getEmail());
                u.setCountry(user.getCountry());
                return true;
            }
        }
        return false;
    }
}
