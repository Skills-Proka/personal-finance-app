package com.finance.ui.command;

public interface Command {
    /**
     * Выполняет команду
     * @return true если успешно
     */
    boolean execute();

    /**
     * Получает описание команды
     * @return описание
     */
    String getDescription();

    /**
     * Получает примеры использования комманд
     * @return строка с примерами
     */
    String getUsageExamples();
}
