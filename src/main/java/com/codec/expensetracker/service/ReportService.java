package com.codec.expensetracker.service;

import com.codec.expensetracker.dto.CategoryBreakdown;
import com.codec.expensetracker.dto.CategoryTotal;
import com.codec.expensetracker.dto.MonthlyReport;
import com.codec.expensetracker.dto.SummaryResponse;
import com.codec.expensetracker.dto.TransactionResponse;
import com.codec.expensetracker.model.Transaction;
import com.codec.expensetracker.model.TransactionType;
import com.codec.expensetracker.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private static final LocalDate MIN_DATE = LocalDate.of(1900, 1, 1);
    private static final LocalDate MAX_DATE = LocalDate.of(2999, 12, 31);

    private final TransactionRepository transactionRepository;
    private final TransactionService transactionService;

    public ReportService(TransactionRepository transactionRepository, TransactionService transactionService) {
        this.transactionRepository = transactionRepository;
        this.transactionService = transactionService;
    }

    public SummaryResponse summary(LocalDate from, LocalDate to) {
        LocalDate start = from == null ? MIN_DATE : from;
        LocalDate end = to == null ? MAX_DATE : to;
        checkRange(start, end);

        BigDecimal income = orZero(transactionRepository.sumByType(TransactionType.INCOME, start, end));
        BigDecimal expense = orZero(transactionRepository.sumByType(TransactionType.EXPENSE, start, end));
        long count = transactionRepository.countByTransactionDateBetween(start, end);
        return new SummaryResponse(from, to, income, expense, income.subtract(expense), count);
    }

    public List<CategoryBreakdown> byCategory(TransactionType type, LocalDate from, LocalDate to) {
        LocalDate start = from == null ? MIN_DATE : from;
        LocalDate end = to == null ? MAX_DATE : to;
        checkRange(start, end);

        List<CategoryTotal> totals = transactionRepository.totalsByCategory(type, start, end);
        BigDecimal grandTotal = totals.stream()
                .map(CategoryTotal::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return totals.stream().map(t -> {
            BigDecimal pct = grandTotal.signum() == 0
                    ? BigDecimal.ZERO
                    : t.total().multiply(BigDecimal.valueOf(100)).divide(grandTotal, 1, RoundingMode.HALF_UP);
            return new CategoryBreakdown(t.category(), t.total(), pct);
        }).toList();
    }

    public List<MonthlyReport> monthly(int year) {
        if (year < 1900 || year > 2999) {
            throw new IllegalArgumentException("year must be between 1900 and 2999");
        }
        BigDecimal[] income = new BigDecimal[12];
        BigDecimal[] expense = new BigDecimal[12];
        for (int i = 0; i < 12; i++) {
            income[i] = BigDecimal.ZERO;
            expense[i] = BigDecimal.ZERO;
        }

        List<Transaction> all = transactionRepository
                .findByTransactionDateBetween(LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
        for (Transaction t : all) {
            int idx = t.getTransactionDate().getMonthValue() - 1;
            if (t.getType() == TransactionType.INCOME) {
                income[idx] = income[idx].add(t.getAmount());
            } else {
                expense[idx] = expense[idx].add(t.getAmount());
            }
        }

        List<MonthlyReport> result = new java.util.ArrayList<>();
        for (int i = 0; i < 12; i++) {
            String name = Month.of(i + 1).getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            result.add(new MonthlyReport(i + 1, name, income[i], expense[i], income[i].subtract(expense[i])));
        }
        return result;
    }

    public String exportCsv(LocalDate from, LocalDate to) {
        List<TransactionResponse> rows = transactionService.search(null, null, from, to);
        StringBuilder sb = new StringBuilder("Date,Type,Category,Title,Amount,Notes\r\n");
        for (TransactionResponse r : rows) {
            sb.append(r.date()).append(',')
                    .append(r.type()).append(',')
                    .append(csv(r.categoryName())).append(',')
                    .append(csv(r.title())).append(',')
                    .append(r.amount().toPlainString()).append(',')
                    .append(csv(r.notes())).append("\r\n");
        }
        return sb.toString();
    }

    private static void checkRange(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("'from' date must not be after 'to' date");
        }
    }

    private static BigDecimal orZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    /** Escapes a CSV field and neutralises spreadsheet formula injection (=, +, -, @). */
    private static String csv(String value) {
        if (value == null) {
            return "";
        }
        String s = value;
        if (!s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0) {
            s = "'" + s;
        }
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
            s = "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
