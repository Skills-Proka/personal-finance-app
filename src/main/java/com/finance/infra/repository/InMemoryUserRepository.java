package com.finance.infra.repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.finance.core.model.User;
import com.finance.core.port.UserRepository;

public class InMemoryUserRepository implements UserRepository {
    private final Map<String, User> users = new HashMap<>();

    @Override
    public void save(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Пользователь не может быть null");
        }
        users.put(user.getLogin(), user);
    }

    @Override
    public Optional<User> findByLogin(String login) {
        return Optional.ofNullable(users.get(login));
    }

    @Override
    public boolean existsByLogin(String login) {
        return users.containsKey(login);
    }

    @Override
    public long count() {
        return users.size();
    }

    @Override
    public boolean deleteByLogin(String login) {
        return users.remove(login) != null;
    }

    @Override
    public void deleteAll() {
        users.clear();
    }
}
