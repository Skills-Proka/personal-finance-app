package com.finance.infra.persistence;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import com.finance.core.model.*;
import com.finance.core.port.DataPersistencePort;

public class JsonDataPersistence implements DataPersistencePort {
    private static final String DATA_DIR = "data/wallets";
    private static final String USERS_FILE = "data/users.json";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    
    public JsonDataPersistence() {
        createDataDirectory();
    }

    private void createDataDirectory() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать директория данных", e);
        }
    }

    @Override
    public void saveWallet(Wallet wallet) {
        if (wallet == null) {
            throw new IllegalArgumentException("Кошелек не может быть null");
        }

        JSONObject json = new JSONObject();
        json.put("userId", wallet.getUserId());
        json.put("balance", wallet.getBalance());

        JSONArray transactionsArray = new JSONArray();
        for (Transaction t : wallet.getTransactions()) {
            JSONObject txJson = new JSONObject();
            txJson.put("id", t.getId());
            txJson.put("type", t.getType().name());
            txJson.put("category", t.getCategory());
            txJson.put("amount", t.getAmount());
            txJson.put("description", t.getDescription());
            txJson.put("timestamp", t.getTimestamp().format(DATE_FORMATTER));
            transactionsArray.put(txJson); 
        }
        json.put("transactions", transactionsArray);

        JSONObject budgetsJson = new JSONObject();
        for (Budget b : wallet.getBudgets().values()) {
            JSONObject budgetJson = new JSONObject();
            budgetJson.put("limitAmount", b.getLimitAmount());
            budgetJson.put("spentAmount", b.getSpentAmount());
            budgetsJson.put(b.getCategory(), budgetJson);
        }
        json.put("budgets", budgetsJson);

        String filename = DATA_DIR + "/" + wallet.getUserId() + ".json";
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write(json.toString(2));
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при сохранении кошелька", e);
        }
    }

    @Override
    public Wallet loadWallet(String userId) {
        String filename = DATA_DIR + "/" + userId + ".json";
        File file = new File(filename);

        if (!file.exists()) {
            return null;
        }

        try {
            String content = new String(Files.readAllBytes(Paths.get(filename)));
            JSONObject json = new JSONObject(content);

            Wallet wallet = new Wallet(userId);
            wallet.setBalanceDirectly(json.getDouble("balance"));

            JSONArray transactionsArray = json.getJSONArray("transactions");
            for (int i = 0; i < transactionsArray.length(); i++) {
                JSONObject txJson = transactionsArray.getJSONObject(i);
                Transaction tx = new Transaction(
                    txJson.getString("id"),
                    TransactionType.valueOf(txJson.getString("type")),
                    txJson.getString("category"),
                    txJson.getDouble("amount"),
                    txJson.getString("description"),
                    LocalDateTime.parse(txJson.getString("timestamp"), DATE_FORMATTER)
                );
                wallet.addTransactionDirectly(tx);
            }

            JSONObject budgetsJson = json.getJSONObject("budgets");
            for (String category : budgetsJson.keySet()) {
                JSONObject budgetJson = budgetsJson.getJSONObject(category);
                Budget budget = new Budget(category, budgetJson.getDouble("limitAmount"));
                budget.setSpentAmountDirectly(budgetJson.getDouble("spentAmount"));
                wallet.addBudgetDirectly(budget);
            }

            return wallet;
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при загрузке кошелька", e);
        }
    } 

    @Override
    public void saveUsers(List<User> users) {
        JSONArray jsonArray = new JSONArray();
        for (User u : users) {
            JSONObject json = new JSONObject();
            json.put("login", u.getLogin());
            json.put("passwordHash", u.getPasswordHash());
            json.put("createdAt", u.getCreatedAt());
            jsonArray.put(json);
        }

        try (FileWriter writer = new FileWriter(USERS_FILE)) {
            writer.write(jsonArray.toString(2));
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при сохранении пользователей", e);
        }
    }

    @Override
    public List<User> loadUsers() {
        List<User> users = new ArrayList<>();
        File file = new File(USERS_FILE);

        if (!file.exists()) {
            return users;
        }

        try {
            String content = new String(Files.readAllBytes(Paths.get(USERS_FILE)));
            JSONArray jsonArray = new JSONArray(content);

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject json = jsonArray.getJSONObject(i);
                User user = new User(json.getString("login"), json.getString("passwordHash"));
                users.add(user);
            }
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при загрузке пользователей", e);
        }

        return users;
    }

    @Override
    public boolean walletExists(String userId) {
        return new File(DATA_DIR + "/" + userId + ".json").exists();
    }

    @Override
    public boolean deleteWallet(String userId) {
        return new File(DATA_DIR + "/" + userId + ".json").delete();
    }

    @Override
    public void exportToCsv(String userId, String filePath) {
        Wallet wallet = loadWallet(userId);
        if (wallet == null) {
            throw new RuntimeException("Кошелек не найден");
        }

        try (FileWriter writer = new FileWriter(filePath)) {
            writer.append("Тип,Категория,Сумма,Описание,Дата\n");

            for (Transaction t : wallet.getTransactions()) {
                writer.append(String.format("%s,%s,%.2f,%s,%s\n",
                    t.getType().getDisplayName(),
                    t.getCategory(),
                    t.getAmount(),
                    t.getDescription(),
                    t.getTimestamp().format(DATE_FORMATTER)
                ));
            }
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при экспорте в CSV", e);
        }
    }

    @Override
    public void exportToJson(String userId, String filePath) {
        Wallet wallet = loadWallet(userId);
        if (wallet == null) {
            throw new RuntimeException("Кошелёк не найден");
        }

        try (FileWriter writer = new FileWriter(filePath)) {
            JSONObject json = new JSONObject();
            json.put("userId", userId);
            json.put("exportDate", LocalDateTime.now().format(DATE_FORMATTER));

            JSONArray transactionsArray = new JSONArray();
            for (Transaction t : wallet.getTransactions()) {
                JSONObject txJson = new JSONObject();
                txJson.put("type", t.getType().getDisplayName());
                txJson.put("category", t.getCategory());
                txJson.put("amount", t.getAmount());
                txJson.put("description", t.getDescription());
                txJson.put("timestamp", t.getTimestamp().format(DATE_FORMATTER));
                transactionsArray.put(txJson);
            }
            json.put("transactions", transactionsArray);

            writer.write(json.toString(2));
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при экспорте в JSON", e);
        }
    }

    @Override
    public void importFromCsv(String userId, String filePath) {
        throw new UnsupportedOperationException("Импорт из CSV пока не реализован");
    }

    @Override
    public void importFromJson(String userId, String filePath) {
        throw new UnsupportedOperationException("Импорт из JSON пока не реализован");
    }
}
