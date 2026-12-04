package com.codec.expensetracker.dto;

import java.math.BigDecimal;

public record CategoryBreakdown(String category, BigDecimal total, BigDecimal percentage) {
}
