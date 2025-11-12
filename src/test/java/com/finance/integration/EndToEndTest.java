package com.finance.integration;

import com.finance.core.model.User;
import com.finance.core.port.*;
import com.finance.infra.repository.InMemoryUserRepository;
import com.finance.infra.repository.InMemoryWalletRepository;
import com.finance.infra.util.DefaultValidation;
import com.finance.infra.util.ConsoleNotification;
import com.finance.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

public class EndToEndTest {
    private AuthService authService;
    private FinanceService financeService;
    private BudgetService budgetService;
    private WalletService walletService;
    private TransferService transferService;

    @BeforeEach
    public void setUp() {
        UserRepository userRepository = new InMemoryUserRepository();
        WalletRepository walletRepository = new InMemoryWalletRepository();
        ValidationPort validation = new DefaultValidation();
        NotificationPort notification = new ConsoleNotification();

        authService = new AuthService(userRepository, walletRepository, validation);
        financeService = new FinanceService(walletRepository, validation, notification);
        budgetService = new BudgetService(walletRepository, validation, notification);
        walletService = new WalletService(walletRepository);
        transferService = new TransferService(walletRepository, notification);
    }

    @Test
    public void testFullUserWorkflow() {
        User user = authService.register("alice", "password123");
        assertThat(user).isNotNull();

        boolean authenticated = authService.authenticate("alice", "password123");
        assertThat(authenticated).isTrue();

        financeService.addIncome("alice", "Зарплата", 100000, "Месячная зарплата");
        assertThat(financeService.getTotalIncome("alice")).isEqualTo(100000);

        budgetService.setBudget("alice", "Еда", 10000);
        budgetService.setBudget("alice", "Развлечения", 5000);

        financeService.addExpense("alice", "Еда", 3000, "Продукты");
        financeService.addExpense("alice", "Еда", 2000, "Обед");
        financeService.addExpense("alice", "Развлечения", 2000, "Кино");

        double totalExpense = financeService.getTotalExpense("alice");
        assertThat(totalExpense).isEqualTo(7000);

        var budgetEda = budgetService.getBudget("alice", "Еда");
        assertThat(budgetEda).isPresent();
        assertThat(budgetEda.get().getSpentAmount()).isEqualTo(5000);
        assertThat(budgetEda.get().getRemainingAmount()).isEqualTo(5000);

        assertThat(budgetEda.get().isExceeded()).isFalse();

        financeService.addExpense("alice", "Еда", 6000, "Ресторан");

        budgetEda = budgetService.getBudget("alice", "Еда");
        assertThat(budgetEda.get().isExceeded()).isTrue();
        assertThat(budgetEda.get().getSpentAmount()).isEqualTo(11000);
    }

    @Test
    public void testTransferBetweenUsers() {
        authService.register("alice", "password123");
        authService.register("bob", "password456");

        financeService.addIncome("alice", "Зарплата", 50000, "");

        transferService.transfer("alice", "bob", 10000, "Дарю");

        double aliceBalance = financeService.getTotalIncome("alice") - financeService.getTotalExpense("alice");
        double bobBalance = financeService.getTotalIncome("bob") - financeService.getTotalExpense("bob");

        assertThat(aliceBalance).isEqualTo(40000);
        assertThat(bobBalance).isEqualTo(10000);
    }

    @Test
    public void testMultipleCategoriesAndBudgets() {
        authService.register("charlie", "password123");

        financeService.addIncome("charlie", "Зарплата", 200000, "");

        budgetService.setBudget("charlie", "Еда", 20000);
        budgetService.setBudget("charlie", "Развлечения", 10000);
        budgetService.setBudget("charlie", "Коммунальные", 15000);

        financeService.addExpense("charlie", "Еда", 8000, "");
        financeService.addExpense("charlie", "Еда", 7000, "");
        financeService.addExpense("charlie", "Развлечения", 5000, "");
        financeService.addExpense("charlie", "Развлечения", 6000, "");
        financeService.addExpense("charlie", "Коммунальные", 10000, "");

        var categories = financeService.getAllCategories("charlie");
        assertThat(categories).hasSize(4);

        double foodExpense = financeService.getExpenseByCategory("charlie", "Еда");
        double entertainmentExpense = financeService.getExpenseByCategory("charlie", "Развлечения");
        double utilitiesExpense = financeService.getExpenseByCategory("charlie", "Коммунальные");

        assertThat(foodExpense).isEqualTo(15000);
        assertThat(entertainmentExpense).isEqualTo(11000);
        assertThat(utilitiesExpense).isEqualTo(10000);

        var budgetEda = budgetService.getBudget("charlie", "Еда");
        var budgetRazv = budgetService.getBudget("charlie", "Развлечения");

        assertThat(budgetEda.get().isExceeded()).isFalse();
        assertThat(budgetRazv.get().isExceeded()).isTrue();
    }

    @Test
    public void testInvalidTransferToNonExistentUser() {
        authService.register("alice", "password123");
        financeService.addIncome("alice", "Зарплата", 50000, "");

        assertThatThrownBy(() -> 
            transferService.transfer("alice", "nonexistent", 10000, ""))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("не найден");
    }

    @Test
    public void testInsufficientFundsForTransfer() {
        authService.register("alice", "password123");
        authService.register("bob", "password456");

        financeService.addIncome("alice", "Зарплата", 5000, "");

        assertThatThrownBy(() -> 
            transferService.transfer("alice", "bob", 10000, ""))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Недостаточно");
    }
}
