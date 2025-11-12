package com.finance.infra.util;

import com.finance.core.port.ValidationPort;

public class DefaultValidation implements ValidationPort {
    private static final int MIN_LOGIN_LENGTH = 3;
    private static final int MAX_LOGIN_LENGTH = 20;
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final String LOGIN_PATTERN = "^[a-zA-Z0-9_-]+$";

    @Override
    public boolean isValidLogin(String login) {
        if (login == null || login.isBlank()) {
            return false;
        }
        if (login.length() < MIN_LOGIN_LENGTH || login.length() > MAX_LOGIN_LENGTH) {
            return false;
        }
        return login.matches(LOGIN_PATTERN);
    }

    @Override
    public boolean isValidPassword(String password) {
        if (password == null || password.isBlank()) {
            return false;
        }
        return password.length() >= MIN_PASSWORD_LENGTH;
    }

    @Override
    public boolean isValidAmount(double amount) {
        return amount > 0 && !Double.isNaN(amount) && !Double.isInfinite(amount);
    }

    @Override
    public boolean isValidCategory(String category) {
        return category != null && !category.isBlank();
    }

    @Override
    public String getLoginErrorMessage() {
        return String.format("Логин должен содержать от %d до %d символов (буквы, цифры, '-', '_')", MIN_LOGIN_LENGTH, MAX_LOGIN_LENGTH);
    }

    @Override 
    public String getPasswordErrorMessage() {
        return String.format("Пароль должен содержать минимум %d символов", MIN_PASSWORD_LENGTH);
    }

    @Override
    public String getAmountErrorMessage() {
        return "Сумма должна быть положительным числом";
    }

    @Override
    public String getCategoryErrorMessage() {
        return "Категория не может быть пустой";
    }
}
