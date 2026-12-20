package com.chandan.ledger;

import java.util.Arrays;
import java.util.StringJoiner;
import java.util.stream.Collectors;

public enum Category {
    FOOD, RENT, TRAVEL, SHOPPING, BILLS, OTHER;

    public static String allNames() {
        StringJoiner stringJoiner = new StringJoiner(", ");
        for (Category c : Category.values()) {
            stringJoiner.add(c.name());
        }
        // return stringJoiner.toString();
        return Arrays.stream(Category.values()).map(mapper -> mapper.name()).collect(Collectors.joining(", "));
    }
}
