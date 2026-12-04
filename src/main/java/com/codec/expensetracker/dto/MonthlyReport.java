package com.codec.expensetracker.dto;

import java.math.BigDecimal;

public record MonthlyReport(int month, String monthName, BigDecimal income, BigDecimal expense, BigDecimal balance) {
}
