package com.finance.service;

import com.finance.core.model.Wallet;
import com.finance.core.port.WalletRepository;
import com.finance.core.port.ValidationPort;
import com.finance.core.port.NotificationPort;
import com.finance.infra.repository.InMemoryWalletRepository;
import com.finance.infra.util.DefaultValidation;
import com.finance.infra.util.ConsoleNotification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

public class BudgetServiceTest {
    private BudgetService budgetService;
    private FinanceService financeService;
    private WalletRepository walletRepository;
    private ValidationPort validation;
    private NotificationPort notification;

    @BeforeEach
    public void setUp() {
        walletRepository = new InMemoryWalletRepository();
        validation = new DefaultValidation();
        notification = new ConsoleNotification();
        budgetService = new BudgetService(walletRepository, validation, notification);
        financeService = new FinanceService(walletRepository, validation, notification);

        Wallet wallet = new Wallet("testuser");
        walletRepository.save(wallet);
    }

    @Test
    public void testSetBudget() {
        budgetService.setBudget("testuser", "Еда", 5000);

        var budget = budgetService.getBudget("testuser", "Еда");
        assertThat(budget).isPresent();
        assertThat(budget.get().getLimitAmount()).isEqualTo(5000);
    }

    @Test
    public void testSetBudgetWithInvalidAmount() {
        assertThatThrownBy(() -> 
            budgetService.setBudget("testuser", "Еда", -100))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    public void testRemoveBudget() {
        budgetService.setBudget("testuser", "Еда", 5000);

        budgetService.removeBudget("testuser", "Еда");

        var budget = budgetService.getBudget("testuser", "Еда");
        assertThat(budget).isEmpty();
    }

    @Test
    public void testGetAllBudgets() {
        budgetService.setBudget("testuser", "Еда", 5000);
        budgetService.setBudget("testuser", "Развлечения", 3000);

        var budgets = budgetService.getAllBudgets("testuser");

        assertThat(budgets).hasSize(2).containsKeys("Еда", "Развлечения");
    }

    @Test
    public void testBudgetExceeded() {
        budgetService.setBudget("testuser", "Еда", 5000);
        financeService.addIncome("testuser", "Зарплата", 50000, "");
        financeService.addExpense("testuser", "Еда", 6000, "");

        var budget = budgetService.getBudget("testuser", "Еда");

        assertThat(budget.get().isExceeded()).isTrue();
        assertThat(budget.get().getRemainingAmount()).isEqualTo(-1000);
    }

    @Test
    public void testBudgetNear80Percent() {
        budgetService.setBudget("testuser", "Еда", 5000);
        financeService.addIncome("testuser", "Зарплата", 50000, "");
        financeService.addExpense("testuser", "Еда", 4100, "");

        var budget = budgetService.getBudget("testuser", "Еда");

        assertThat(budget.get().isNear80Percent()).isTrue();
        assertThat(budget.get().getPercentageUsed()).isGreaterThanOrEqualTo(80);
    }

    @Test
    public void testGetBudgetSummary() {
        budgetService.setBudget("testuser", "Еда", 5000);
        budgetService.setBudget("testuser", "Развлечения", 3000);
        financeService.addIncome("testuser", "Зарплата", 50000, "");
        financeService.addExpense("testuser", "Еда", 3000, "");
        financeService.addExpense("testuser", "Развлечения", 2000, "");

        var summary = budgetService.getBudgetSummary("testuser");

        assertThat(summary).hasSize(2);
        assertThat(summary.get("Еда").get("spent")).isEqualTo(3000.0);
        assertThat(summary.get("Еда").get("remaining")).isEqualTo(2000.0);
    }
}
