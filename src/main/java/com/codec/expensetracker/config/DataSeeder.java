package com.codec.expensetracker.config;

import com.codec.expensetracker.model.Category;
import com.codec.expensetracker.model.Transaction;
import com.codec.expensetracker.model.TransactionType;
import com.codec.expensetracker.repository.CategoryRepository;
import com.codec.expensetracker.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Seeds default categories (and optional demo data) on first start. */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final List<String> DEFAULT_CATEGORIES = List.of(
            "Food", "Transport", "Rent", "Utilities", "Entertainment",
            "Health", "Shopping", "Salary", "Other");

    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final boolean seedDemoData;

    public DataSeeder(CategoryRepository categoryRepository,
                      TransactionRepository transactionRepository,
                      @Value("${app.seed-demo-data:false}") boolean seedDemoData) {
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        this.seedDemoData = seedDemoData;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            for (String name : DEFAULT_CATEGORIES) {
                categoryRepository.save(new Category(name));
            }
        }
        if (seedDemoData && transactionRepository.count() == 0) {
            LocalDate firstOfMonth = LocalDate.now().withDayOfMonth(1);
            for (int monthsBack = 0; monthsBack < 3; monthsBack++) {
                LocalDate base = firstOfMonth.minusMonths(monthsBack);
                add("Monthly salary", "4000.00", TransactionType.INCOME, base, "Salary");
                add("Groceries", "180.50", TransactionType.EXPENSE, base.plusDays(1), "Food");
                add("Apartment rent", "1200.00", TransactionType.EXPENSE, base.plusDays(1), "Rent");
                add("Metro pass", "55.00", TransactionType.EXPENSE, base.plusDays(2), "Transport");
                add("Electricity bill", "72.30", TransactionType.EXPENSE, base.plusDays(2), "Utilities");
                add("Movie night", "24.00", TransactionType.EXPENSE, base.plusDays(3), "Entertainment");
            }
        }
    }

    private void add(String title, String amount, TransactionType type, LocalDate date, String categoryName) {
        Category category = categoryRepository.findByNameIgnoreCase(categoryName).orElse(null);
        if (category == null) {
            return;
        }
        Transaction t = new Transaction();
        t.setTitle(title);
        t.setAmount(new BigDecimal(amount));
        t.setType(type);
        t.setTransactionDate(date);
        t.setCategory(category);
        transactionRepository.save(t);
    }
}
