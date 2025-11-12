package com.finance.service;

import java.util.Optional;

import com.finance.core.model.Wallet;
import com.finance.core.port.WalletRepository;

public class WalletService {
    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    /**
     * Получает кошелек пользователя
     * @param userId id
     * @return Optional с кошельком
     */
    public Optional<Wallet> getWallet(String userId) {
        return walletRepository.findByUserId(userId);
    }

    /**
     * Создает новый кошелек для пользователя
     * @param userId id
     * @return кошелек
     * @throws IllegalArgumentException если кошелек уже существует
     */
    public Wallet createWallet(String userId) {
        if (walletRepository.existsByUserId(userId)) {
            throw new IllegalArgumentException("Кошелек для пользователя '" + userId + "' уже существует");
        }

        Wallet wallet = new Wallet(userId);
        walletRepository.save(wallet);
        return wallet;
    }

    /**
     * Сохраняет кошелек
     * @param wallet кошелек
     */
    public void saveWallet(Wallet wallet) {
        walletRepository.save(wallet);
    }

    /**
     * Получает текущий баланс кошелька
     * @param userId id
     * @return баланс или 0 если кошелька нет
     */
    public double getBalance(String userId) {
        return walletRepository.findByUserId(userId)
            .map(Wallet::getBalance)
            .orElse(0.0);
    }

    /**
     * Проверяет существование кошелька
     * @param userId
     * @return true если существует 
     */
    public boolean walletExists(String userId) {
        return walletRepository.existsByUserId(userId);
    }

    /**
     * Удаляет кошелек
     * @param userId id
     * @return true если удален
     */
    public boolean deleteWallet(String userId) {
        return walletRepository.deleteByUserId(userId);
    }
}
