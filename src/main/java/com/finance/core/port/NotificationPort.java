package com.finance.core.port;

public interface NotificationPort {
    
    /**
     * Отправляет информационное сообщение
     * @param message текст сообщения
     */
    void info(String message);

    /**
     * Отправляет сообщение об ошибке
     * @param message текст сообщения
     */
    void error(String message);

    /**
     * Отправляет предупреждение
     * @param message текст
     */
    void warning(String message);

    /**
     * Отправляет сообщение об успехе
     * @param message текст 
     */
    void success(String message);

    /**
     * Отправляет сообщение при превышении бюджета
     * @param category категория
     * @param spent потрачено
     * @param limit лимит 
     */
    void budgetExceeded(String category, double spent, double limit);

    /**
     * Отправвляет сообщение при приближении к 80% лимита
     * @param category категория
     * @param percentage процент использованного лимита
     */
    void budgetNear80Percent(String category, double percentage);

    /**
     * Отправляет сообщение при отрицательном балансе
     * @param balance
     */
    void negativeBalance(double balance);

    /**
     * Отправляет сообщение при успешном переводе
     * @param recipient получатель
     * @param amount сумма
     */
    void transferSuccess(String recipient, double amount);
}
