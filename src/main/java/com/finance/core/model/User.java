package com.finance.core.model;

import java.util.Objects;

public class User {
    private final String login;
    private final String passwordHash;
    private final Long createdAt;

    public User(String login, String passwordHash) {
        this.login = login;
        this.passwordHash = passwordHash;
        this.createdAt = System.currentTimeMillis();
    }

    public String getLogin() {
        return login;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(login, user.login);
    }

    @Override
    public int hashCode() {
        return Objects.hash(login);
    }

    @Override
    public String toString() {
        return String.format("User{login='%s'}", login);
    }
}
