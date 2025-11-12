package com.finance.service;

import com.finance.core.model.User;
import com.finance.core.port.UserRepository;
import com.finance.core.port.WalletRepository;
import com.finance.core.port.ValidationPort;
import com.finance.infra.repository.InMemoryUserRepository;
import com.finance.infra.repository.InMemoryWalletRepository;
import com.finance.infra.util.DefaultValidation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

public class AuthServiceTest {
    private AuthService authService;
    private UserRepository userRepository;
    private WalletRepository walletRepository;
    private ValidationPort validation;

    @BeforeEach
    public void setUp() {
        userRepository = new InMemoryUserRepository();
        walletRepository = new InMemoryWalletRepository();
        validation = new DefaultValidation();
        authService = new AuthService(userRepository, walletRepository, validation);
    }

    @Test
    public void testRegisterNewUser() {
        String login = "testuser";
        String password = "password123";

        User user = authService.register(login, password);

        assertThat(user).isNotNull();
        assertThat(user.getLogin()).isEqualTo(login);
        assertThat(userRepository.existsByLogin(login)).isTrue();
        assertThat(walletRepository.existsByUserId(login)).isTrue();
    }

    @Test
    public void testRegisterWithInvalidLogin() {
        assertThatThrownBy(() -> authService.register("ab", "password123"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("должен содержать");
    }

    @Test
    public void testRegisterWithInvalidPassword() {
        assertThatThrownBy(() -> authService.register("validuser", "short"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("минимум");
    }

    @Test
    public void testRegisterDuplicateLogin() {
        authService.register("testuser", "password123");

        assertThatThrownBy(() -> authService.register("testuser", "password456"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("уже существует");
    }

    @Test
    public void testAuthenticateWithCorrectCredentials() {
        authService.register("testuser", "password123");

        boolean result = authService.authenticate("testuser", "password123");

        assertThat(result).isTrue();
    }

    @Test
    public void testAuthenticateWithWrongPassword() {
        authService.register("testuser", "password123");

        boolean result = authService.authenticate("testuser", "wrongpassword");

        assertThat(result).isFalse();
    }

    @Test
    public void testAuthenticateWithNonExistentUser() {
        boolean result = authService.authenticate("nonexistent", "password123");

        assertThat(result).isFalse();
    }

    @Test
    public void testGetUserByLogin() {
        authService.register("testuser", "password123");

        var user = authService.getUserByLogin("testuser");

        assertThat(user).isPresent();
        assertThat(user.get().getLogin()).isEqualTo("testuser");
    }

    @Test
    public void testGetNonExistentUser() {
        var user = authService.getUserByLogin("nonexistent");

        assertThat(user).isEmpty();
    }

    @Test
    public void testUserExists() {
        authService.register("testuser", "password123");

        assertThat(authService.userExists("testuser")).isTrue();
        assertThat(authService.userExists("nonexistent")).isFalse();
    }
}
