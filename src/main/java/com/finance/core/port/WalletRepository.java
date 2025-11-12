package com.finance.core.port;

import java.util.Optional;

import com.finance.core.model.Wallet;

public interface WalletRepository {
    
    /**
     * Сохраняет кошелек
     * @param wallet кошелек
     */
    void save(Wallet wallet);

    /**
     * Находит кошелек
     * @param userId id
     * @return Optional с кошельком
     */
    Optional<Wallet> findByUserId(String userId);

    /**
     * Проверяет, существует ли кошелек у пользователя
     * @param userId id
     * @return true если существует
     */
    boolean existsByUserId(String userId);

    /**
     *Удаляет кошелек
     @param userId id
     @return true усли кошелек был удален 
     */
    boolean deleteByUserId(String userId);

    /**
     * удаляет все кошельки
     */
    void deleteAll();

    /**
     * получает кол-во всех кошельков
     * @return кол-во кошельков
     */
    long count();
}
