package com.finance.infra.repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.finance.core.model.Wallet;
import com.finance.core.port.WalletRepository;

public class InMemoryWalletRepository implements WalletRepository {
    private final Map<String, Wallet> wallets = new HashMap<>();

    @Override
    public void save(Wallet wallet) {
        if (wallet == null) {
            throw new IllegalArgumentException("Кошелек не может быть null");
        }
        wallets.put(wallet.getUserId(), wallet);
    }

    @Override
    public Optional<Wallet> findByUserId(String userId) {
        return Optional.ofNullable(wallets.get(userId));
    }

    @Override
    public boolean existsByUserId(String userId) {
        return wallets.containsKey(userId);
    }

    @Override
    public boolean deleteByUserId(String userId) {
        return wallets.remove(userId) != null;
    }    

    @Override
    public void deleteAll() {
        wallets.clear();
    }

    @Override
    public long count() {
        return wallets.size();
    }
}
