package com.finance.service;

import com.finance.core.model.Wallet;
import com.finance.core.port.WalletRepository;
import com.finance.infra.repository.InMemoryWalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

public class WalletServiceTest {
    private WalletService walletService;
    private WalletRepository walletRepository;

    @BeforeEach
    public void setUp() {
        walletRepository = new InMemoryWalletRepository();
        walletService = new WalletService(walletRepository);
    }

    @Test
    public void testCreateWallet() {
        Wallet wallet = walletService.createWallet("testuser");

        assertThat(wallet).isNotNull();
        assertThat(wallet.getUserId()).isEqualTo("testuser");
        assertThat(wallet.getBalance()).isEqualTo(0);
    }

    @Test
    public void testCreateDuplicateWallet() {
        walletService.createWallet("testuser");

        assertThatThrownBy(() -> walletService.createWallet("testuser"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("уже существует");
    }

    @Test
    public void testGetWallet() {
        walletService.createWallet("testuser");

        var wallet = walletService.getWallet("testuser");

        assertThat(wallet).isPresent();
        assertThat(wallet.get().getUserId()).isEqualTo("testuser");
    }

    @Test
    public void testGetBalance() {
        walletService.createWallet("testuser");

        double balance = walletService.getBalance("testuser");

        assertThat(balance).isEqualTo(0);
    }

    @Test
    public void testWalletExists() {
        walletService.createWallet("testuser");

        assertThat(walletService.walletExists("testuser")).isTrue();
        assertThat(walletService.walletExists("nonexistent")).isFalse();
    }

    @Test
    public void testDeleteWallet() {
        walletService.createWallet("testuser");

        boolean deleted = walletService.deleteWallet("testuser");

        assertThat(deleted).isTrue();
        assertThat(walletService.walletExists("testuser")).isFalse();
    }
}
