package com.finance.core.port;

import java.util.Optional;

import com.finance.core.model.User;

public interface UserRepository {
    
    /**
     * Сохраняет пользователя
     * @param user пользователь
     */
    void save(User user);

    /**
     * Находит пользователя по логину
     * @param login логин
     * @return Optional с пользователем
     */
    Optional<User> findByLogin(String login);

    /**
     * Проверяет существование пользователя
     * @param login логин
     * @return true если пользователь существует
     */
    boolean existsByLogin(String login);

    /**
     * Получает кол-во всех пользователей
     * @return кол-во пользователей
     */
    long count();

    /**
     * Удалет пользователя
     * @param login логин
     * @return true если удалил
     */
    boolean deleteByLogin(String login);

    /**
     * удаляет всех пользователей
     */
    void deleteAll();
}
