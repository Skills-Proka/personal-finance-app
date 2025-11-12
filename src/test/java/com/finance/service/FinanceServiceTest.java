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

public class FinanceServiceTest {
    private FinanceService financeService;
    private WalletRepository walletRepository;
    private ValidationPort validation;
    private NotificationPort notification;

    @BeforeEach
    public void setUp() {
        walletRepository = new InMemoryWalletRepository();
        validation = new DefaultValidation();
        notification = new ConsoleNotification();
        financeService = new FinanceService(walletRepository, validation, notification);

        Wallet wallet = new Wallet("testuser");
        walletRepository.save(wallet);
    }

    @Test
    public void testAddIncome() {
        financeService.addIncome("testuser", "Зарплата", 50000, "Месячная зарплата");

        assertThat(financeService.getTotalIncome("testuser")).isEqualTo(50000);
    }

    @Test
    public void testAddExpense() {
        financeService.addIncome("testuser", "Зарплата", 50000, "");

        financeService.addExpense("testuser", "Еда", 5000, "Продукты");

        assertThat(financeService.getTotalExpense("testuser")).isEqualTo(5000);
    }

    @Test
    public void testAddExpenseWithInvalidAmount() {
        assertThatThrownBy(() -> 
            financeService.addExpense("testuser", "Еда", -100, ""))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    public void testGetTotalIncome() {
        financeService.addIncome("testuser", "Зарплата", 50000, "");
        financeService.addIncome("testuser", "Бонус", 10000, "");

        double total = financeService.getTotalIncome("testuser");

        assertThat(total).isEqualTo(60000);
    }

    @Test
    public void testGetTotalExpense() {
        financeService.addIncome("testuser", "Зарплата", 50000, "");
        financeService.addExpense("testuser", "Еда", 5000, "");
        financeService.addExpense("testuser", "Развлечения", 3000, "");

        double total = financeService.getTotalExpense("testuser");

        assertThat(total).isEqualTo(8000);
    }

    @Test
    public void testGetIncomeByCategory() {
        financeService.addIncome("testuser", "Зарплата", 50000, "");
        financeService.addIncome("testuser", "Зарплата", 40000, "");

        double income = financeService.getIncomeByCategory("testuser", "Зарплата");

        assertThat(income).isEqualTo(90000);
    }

    @Test
    public void testGetExpenseByCategory() {
        financeService.addIncome("testuser", "Зарплата", 50000, "");
        financeService.addExpense("testuser", "Еда", 3000, "");
        financeService.addExpense("testuser", "Еда", 2000, "");

        double expense = financeService.getExpenseByCategory("testuser", "Еда");

        assertThat(expense).isEqualTo(5000);
    }

    @Test
    public void testGetAllCategories() {
        financeService.addIncome("testuser", "Зарплата", 50000, "");
        financeService.addExpense("testuser", "Еда", 5000, "");
        financeService.addExpense("testuser", "Развлечения", 3000, "");

        var categories = financeService.getAllCategories("testuser");

        assertThat(categories).hasSize(3).contains("Зарплата", "Еда", "Развлечения");
    }

    @Test
    public void testGetTransactions() {
        financeService.addIncome("testuser", "Зарплата", 50000, "");
        financeService.addExpense("testuser", "Еда", 5000, "");

        var transactions = financeService.getTransactions("testuser");

        assertThat(transactions).hasSize(2);
    }
}
