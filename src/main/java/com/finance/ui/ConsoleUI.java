package com.finance.ui;

import com.finance.ui.command.Command;
import com.finance.ui.command.CommandRegistry;
import com.finance.ui.command.impl.*;
import com.finance.service.*;
import com.finance.core.port.*;
import com.finance.infra.repository.InMemoryUserRepository;
import com.finance.infra.repository.InMemoryWalletRepository;
import com.finance.infra.persistence.JsonDataPersistence;
import com.finance.infra.util.*;
import com.finance.ui.formatter.TableFormatter;
import java.util.Scanner;

public class ConsoleUI {
    private final Scanner scanner;
    private final CommandRegistry commandRegistry;
    private final UserSessionHolder sessionHolder;
    private final NotificationPort notification;
    private final DataPersistencePort persistence;
    private boolean running;

    public ConsoleUI() {
        this.scanner = new Scanner(System.in);
        this.commandRegistry = new CommandRegistry();
        this.sessionHolder = new UserSessionHolder();
        this.notification = new ConsoleNotification();
        this.persistence = new JsonDataPersistence();
        this.running = true;

        initializeServices();
    }

    /**
     * Инициализирует все сервисы и команды.
     */
    private void initializeServices() {
        UserRepository userRepository = new InMemoryUserRepository();
        WalletRepository walletRepository = new InMemoryWalletRepository();
        ValidationPort validation = new DefaultValidation();
        TableFormatter formatter = new TableFormatter();

        loadUsersFromFile(userRepository);

        AuthService authService = new AuthService(userRepository, walletRepository, validation);
        WalletService walletService = new WalletService(walletRepository);
        FinanceService financeService = new FinanceService(walletRepository, validation, notification);
        BudgetService budgetService = new BudgetService(walletRepository, validation, notification);
        ReportService reportService = new ReportService(walletRepository);
        TransferService transferService = new TransferService(walletRepository, notification);

        commandRegistry.register("login", 
            new LoginCommand(scanner, authService, walletService, persistence, notification, sessionHolder));
        
        commandRegistry.register("register", 
            new RegisterCommand(scanner, authService, notification));
        
        commandRegistry.register("logout", 
            new LogoutCommand(sessionHolder, walletService, persistence, notification));
        
        commandRegistry.register("add-income", 
            new AddIncomeCommand(scanner, sessionHolder, financeService, notification));
        
        commandRegistry.register("add-expense", 
            new AddExpenseCommand(scanner, sessionHolder, financeService, budgetService, notification));
        
        commandRegistry.register("set-budget", 
            new SetBudgetCommand(scanner, sessionHolder, budgetService, notification));
        
        commandRegistry.register("statistics", 
            new StatisticsCommand(sessionHolder, financeService, budgetService, notification, formatter));
        
        commandRegistry.register("help", 
            new HelpCommand(commandRegistry));

        commandRegistry.register("transfer",
            new TransferCommand(scanner, sessionHolder, transferService, notification));

        commandRegistry.register("balance",
            new BalanceCommand(sessionHolder, walletService, notification));

        commandRegistry.register("transactions",
            new TransactionsCommand(sessionHolder, financeService, notification, formatter));

        commandRegistry.register("budgets",
            new BudgetsCommand(sessionHolder, budgetService, notification, formatter));
    }

    /**
     * Загружает пользователей из файла при запуске.
     */
    private void loadUsersFromFile(UserRepository userRepository) {
        try {
            var users = persistence.loadUsers();
            for (var user : users) {
                userRepository.save(user);
            }
        } catch (Exception e) {
            notification.warning("Не удалось загрузить пользователей из файла");
        }
    }

    /**
     * Сохраняет всех пользователей при выходе.
     */
    private void saveUsersToFile(UserRepository userRepository) {
        // Получаем всех пользователей из репозитория
        // !!!нужно добавить метод в UserRepository для получения всех пользователей
        // Пока сохраняем через persistence
    }

    /**
     * Выводит приветственное сообщение.
     */
    private void printWelcome() {
        System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                                ║");
        System.out.println("║         ПРИЛОЖЕНИЕ УПРАВЛЕНИЯ ЛИЧНЫМИ ФИНАНСАМИ                ║");
        System.out.println("║                                                                ║");
        System.out.println("║  Добро пожаловать!  Введите 'help' для справки по командам.    ║");
        System.out.println("║                                                                ║");
        System.out.println("╚════════════════════════════════════════════════════════════════╝\n");
    }

    /**
     * Выводит подсказку для ввода.
     */
    private void printPrompt() {
        if (sessionHolder.isLoggedIn()) {
            System.out.print("\n " + sessionHolder.getCurrentUser() + " > ");
        } else {
            System.out.print("\n> ");
        }
    }

    /**
     * Запускает главный цикл приложения.
     */
    public void run() {
        printWelcome();

        while (running) {
            try {
                printPrompt();
                String input = scanner.nextLine().trim();

                if (input.isEmpty()) {
                    continue;
                }

                if (input.equalsIgnoreCase("exit") || input.equalsIgnoreCase("quit")) {
                    handleExit();
                    break;
                }

                if (commandRegistry.hasCommand(input)) {
                    Command command = commandRegistry.getCommand(input);
                    command.execute();
                } else {
                    notification.error("Неизвестная команда: '" + input + "'. Введите 'help' для справки.");
                }
            } catch (Exception e) {
                notification.error("Ошибка: " + e.getMessage());
            }
        }

        cleanup();
    }

    /**
     * Обрабатывает выход из приложения.
     */
    private void handleExit() {
        if (sessionHolder.isLoggedIn()) {
            System.out.print("Вы вошли в систему. Выйти без сохранения? (y/n): ");
            String response = scanner.nextLine().trim().toLowerCase();

            if (!response.equals("y")) {
                running = false;
                return;
            }
        }

        notification.success("До свидания!");
        running = false;
    }

    /**
     * Очистка при завершении приложения.
     */
    private void cleanup() {
        scanner.close();
    }
}
