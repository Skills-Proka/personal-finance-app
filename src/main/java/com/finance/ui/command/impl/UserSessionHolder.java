package com.finance.ui.command.impl;

public class UserSessionHolder {
    private String currentUser;

    public UserSessionHolder() {
        this.currentUser = null;
    }

    /**
     * Устанавливает текущего пользователя
     */
    public void setCurrentUser(String login) {
        this.currentUser = login;
    }

    /**
     * Получает текущего пользователя
     */
    public String getCurrentUser() {
        return currentUser;
    }

    /**
     * Проверяет, вошел ли пользователь в систему
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * Выходит из системы
     */
    public void logout() {
        this.currentUser = null;
    }

}
