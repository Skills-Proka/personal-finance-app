package com.finance.ui.command.impl;

import com.finance.ui.command.Command;
import com.finance.ui.command.CommandRegistry;

public class HelpCommand implements Command {
    private final CommandRegistry commandRegistry;

    public HelpCommand(CommandRegistry commandRegistry) {
        this.commandRegistry = commandRegistry;
    }

    @Override
    public boolean execute() {
        System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║          СПРАВКА ПО КОМАНДАМ ПРИЛОЖЕНИЯ УПРАВЛЕНИЯ ФИНАНСАМИ   ║");
        System.out.println("╚════════════════════════════════════════════════════════════════╝\n");

        for (String commandName : commandRegistry.getCommandNames()) {
            Command command = commandRegistry.getCommand(commandName);
            System.out.println("📋 " + commandName);
            System.out.println("   Описание: " + command.getDescription());
            System.out.println("   Использование:");
            for (String line : command.getUsageExamples().split("\n")) {
                System.out.println("     " + line);
            }
            System.out.println();
        }

        System.out.println("╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║                    СОВЕТЫ ПО ИСПОЛЬЗОВАНИЮ                     ║");
        System.out.println("╚════════════════════════════════════════════════════════════════╝");
        System.out.println("• Сначала используйте 'register' для регистрации или 'login' для входа");
        System.out.println("• Добавляйте доходы и расходы с помощью 'add-income' и 'add-expense'");
        System.out.println("• Устанавливайте бюджеты с помощью 'set-budget'");
        System.out.println("• Просматривайте статистику с помощью 'statistics'");
        System.out.println("• Используйте 'logout' чтобы выйти из системы");
        System.out.println("• Используйте 'exit' или 'quit' чтобы закрыть приложение");
        System.out.println();

        return true;
    }

    @Override
    public String getDescription() {
        return "Показать справку по командам";
    }

    @Override
    public String getUsageExamples() {
        return "help\n  - Вывести справку по всем доступным командам";
    }
}
