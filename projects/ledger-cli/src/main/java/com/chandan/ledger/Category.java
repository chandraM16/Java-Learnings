package com.chandan.ledger;

import java.util.Arrays;
import java.util.stream.Collectors;

public enum Category {
    FOOD, RENT, TRAVEL, SHOPPING, BILLS, OTHER;

    public static String allNames() {
        return Arrays.stream(Category.values()).map(mapper -> mapper.name()).collect(Collectors.joining(", "));
    }
}
