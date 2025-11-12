package com.finance.ui.command;

import java.util.*;

public class CommandRegistry {
    private final Map<String, Command> commands = new LinkedHashMap<>();

    /**
     * Регистрирует команду
     */
    public void register(String name, Command command) {
        commands.put(name.toLowerCase(), command);
    }

    /**
     * Получает команду по названию
     */
    public Command getCommand(String name) {
        return commands.get(name.toLowerCase());
    }

    /**
     * Проверяет, существует ли команда
     */
    public boolean hasCommand(String name) {
        return commands.containsKey(name.toLowerCase());
    }

    /**
     * Получает список названий всех команд
     */
    public List<String> getCommandNames() {
        return new ArrayList<>(commands.keySet());
    }

    /**
     * Получает кол-во команд
     */
    public int getCommandCount() {
        return commands.size();
    }
}
