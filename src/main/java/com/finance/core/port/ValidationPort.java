package com.finance.core.port;

public interface ValidationPort {

    /**
     * Проверяет корректность логина
     * @param login логин 
     * @return true если корректен
     */
    boolean isValidLogin(String login);

    /**
     * Проверяет корректность пароля
     * @param password пароль 
     * @return true если  корректен
     */
    boolean isValidPassword(String password);

    /**
     * Проверяет корректность суммы
     * @param amount сумма 
     * @return true если  корректна 
     */
    boolean isValidAmount(double amount);

    /**
     * Проверяет корректность категории
     * @param category категория 
     * @return true если не пустая
     */
    boolean isValidCategory(String category);

    /**
     * Получает сообщение об ошибке валидации логина
     * @return сообщение 
     */
    String getLoginErrorMessage();

    /**
     * Получает сообщение об ошибке валидации пароля
     * @return сообщение 
     */
    String getPasswordErrorMessage();

    /**
     * Получает сообщение об ошибке валидации суммы
     * @return сообщение 
     */
    String getAmountErrorMessage();

    /**
     * Получает сообщение об ошибке валидации категории
     * @return сообщение 
     */
    String getCategoryErrorMessage();
}
