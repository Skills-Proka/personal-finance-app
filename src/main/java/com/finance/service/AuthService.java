package com.finance.service;

import java.util.Optional;

import com.finance.core.model.User;
import com.finance.core.model.Wallet;
import com.finance.core.port.UserRepository;
import com.finance.core.port.ValidationPort;
import com.finance.core.port.WalletRepository;
import com.finance.infra.util.PasswordHasher;

public class AuthService {
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final ValidationPort validation;

    public AuthService(UserRepository userRepository, WalletRepository walletRepository, ValidationPort validation) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.validation = validation;
    }

    /**
     * Регистрирует нового пользователя
     * @param login логин
     * @param password пароль
     * @return зарегистрированный пользователь
     * @throws IllegalArgumentException если некорректны или логин уже занят
     */
    public User register(String login, String password) {
        if (!validation.isValidLogin(login)) {
            throw new IllegalArgumentException(validation.getLoginErrorMessage());
        }
        if (!validation.isValidPassword(password)) {
            throw new IllegalArgumentException(validation.getPasswordErrorMessage());
        }

        if (userRepository.existsByLogin(login)) {
            throw new IllegalArgumentException("Пользователь с логином '" + login + "' уже существует");
        }

        String passwordHash = PasswordHasher.hash(password);
        User user = new User(login, passwordHash);
        userRepository.save(user);

        Wallet wallet = new Wallet(login);
        walletRepository.save(wallet);

        return user;
    }

    /**
     * Авторизует пользователя
     * @param login логин
     * @param password пароль
     * @return true если успешно
     */
    public boolean authenticate(String login, String password) {
        if (login == null || password == null) {
            return false;
        }

        Optional<User> userOpt = userRepository.findByLogin(login);
        if (userOpt.isEmpty()) {
            return false;
        }

        User user = userOpt.get();
        return PasswordHasher.verify(password, user.getPasswordHash());
    }

    /**
     * Получает пользователя по логину
     * @param login;
     * @return Optional с пользователем
     */
    public Optional<User> getUserByLogin(String login) {
        return userRepository.findByLogin(login);
    }

    /**
     * Проверяет существует ли пользователь
     * @param login логин
     * @return true если существует
     */
    public boolean userExists(String login) {
        return userRepository.existsByLogin(login);
    }

    /**
     * Получает кол-во пользователей
     * @return кол-во пользователей
     */
    public long getUserCount() {
        return userRepository.count();
    }
}
