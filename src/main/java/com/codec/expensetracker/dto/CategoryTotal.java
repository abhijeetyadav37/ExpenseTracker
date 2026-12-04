package com.codec.expensetracker.dto;

import java.math.BigDecimal;

/** Query projection used by the repository (category name + summed amount). */
public record CategoryTotal(String category, BigDecimal total) {
}
