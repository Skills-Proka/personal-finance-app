package com.finance.core.port;

import java.util.List;

import com.finance.core.model.User;
import com.finance.core.model.Wallet;

public interface DataPersistencePort {
    /**
     * Сохраняет кошелек в хранилище(файл)
     * @param wallet кошелек
     * @throws RuntimeException если ошибка
     */
    void saveWallet(Wallet wallet);

    /**
     * Закружает кошелек из хранилища
     * @param userId id
     * @return кошелек или null
     * @throws RuntimeException если ошибка
     */
    Wallet loadWallet(String userId);

    /**
     * Сохраняет всех пользователей в хранилище (файл)
     * @param users список пользователей
     * @throws RuntimeException если ошибка
     */
    void saveUsers(List<User> users);

     /**
      * Загружает всех пользователей из хранилища
      * @return список пользователей
      * @throws RuntimeException если ошибка
      */
    List<User> loadUsers();

    /**
     * Проверяет, существует ли сохраненный файл кошелька
     * @param userId id
     * @return true если существует
     */
    boolean walletExists(String userId);

    /**
     * Удаляет файл кошелька
     * @param userId id
     * @return true если удалился
     */
    boolean deleteWallet(String userId);

    /**
     * Экспортирует фин отчет в csv
     * @param userId id
     * @param filePath путь для сохранения
     * @throws RuntimeException если ошибка 
     */
    void exportToCsv(String userId, String filePath);

    /**
     * Экспортирует фин отчет в JSON
     * @param userId id
     * @param filePath путь для сохранения
     * @throws RuntimeException если ошибка
     */
    void exportToJson(String userId, String filePath);

    /**
     * Импортирует фин отчет из CSV
     * @param userId id
     * @param filePath путь к файлу
     * @throws RuntimeException если ошибка
     */
    void importFromCsv(String userId, String filePath);

    /**
     * Импортирует фин отчет из JSON
     * @param userId id
     * @param filePath путь к файлу
     * @throws RuntimeException если ошибка
     */
    void importFromJson(String userId, String filePath);
}
