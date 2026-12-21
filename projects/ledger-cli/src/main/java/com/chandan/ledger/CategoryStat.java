package com.chandan.ledger;

import java.math.BigDecimal;

public record CategoryStat(Category category, int count, BigDecimal total) {
}
