package com.finance;

import com.finance.ui.ConsoleUI;

public class Main {
    
    public static void main(String[] args) {
        try {
            ConsoleUI ui = new ConsoleUI();
            ui.run();
        } catch (Exception e) {
            System.err.println("Критическая ошибка приложения: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
