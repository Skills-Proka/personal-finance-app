package com.finance.infra;

import com.finance.infra.util.PasswordHasher;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

public class PasswordHasherTest {

    @Test
    public void testHashPassword() {
        String hash = PasswordHasher.hash("password123");

        assertThat(hash).isNotNull();
        assertThat(hash).isNotEmpty();
        assertThat(hash).isNotEqualTo("password123");
    }

    @Test
    public void testSamePasswordProducesSameHash() {
        String hash1 = PasswordHasher.hash("password123");
        String hash2 = PasswordHasher.hash("password123");

        assertThat(hash1).isEqualTo(hash2);
    }

    @Test
    public void testDifferentPasswordsProduceDifferentHashes() {
        String hash1 = PasswordHasher.hash("password123");
        String hash2 = PasswordHasher.hash("password456");

        assertThat(hash1).isNotEqualTo(hash2);
    }

    @Test
    public void testVerifyCorrectPassword() {
        String password = "password123";
        String hash = PasswordHasher.hash(password);

        boolean verified = PasswordHasher.verify(password, hash);

        assertThat(verified).isTrue();
    }

    @Test
    public void testVerifyIncorrectPassword() {
        String password = "password123";
        String hash = PasswordHasher.hash(password);

        boolean verified = PasswordHasher.verify("wrongpassword", hash);

        assertThat(verified).isFalse();
    }

    @Test
    public void testHashEmptyPassword() {
        assertThatThrownBy(() -> PasswordHasher.hash(""))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    public void testHashNullPassword() {
        assertThatThrownBy(() -> PasswordHasher.hash(null))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
