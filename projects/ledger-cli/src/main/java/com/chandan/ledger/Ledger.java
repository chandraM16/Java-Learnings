package com.chandan.ledger;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Ledger {

    private final Map<Long, Expense> expenseMap = new HashMap<>();
    private long nextId = 1;
    private static final Map<Category, BigDecimal> MONTHLY_BUDGETS = Map.copyOf(buildBudgets());

    private static final Comparator<Expense> BY_DATE_THEN_ID = Comparator.comparing(Expense::getDate).thenComparingLong(Expense::getId);

    private static final Comparator<CategoryStat> BY_COUNT_DESC_THEN_NAME = Comparator.comparingInt(CategoryStat::count).reversed().thenComparing((s) -> s.category().name());

    public Expense add(LocalDate date, BigDecimal amount, Category category, String description) {
        if (date.isAfter(LocalDate.now())) {
            throw new LedgerException("date is in the future: " + date);
        }
        if (amount.signum() <= 0 || amount.stripTrailingZeros().scale() > 2) {
            throw new LedgerException("amount must be positive with at most 2 decimals: '" + amount + "'");
        }
        Expense expense = new Expense(nextId, date, amount, category, description);
        expenseMap.put(nextId, expense);
        nextId++;
        return expense;
    }

    public List<Expense> listSorted() {
        return expenseMap.values().stream().sorted(BY_DATE_THEN_ID).toList();
    }

    public void delete(long id) {
        Expense removedExpense = expenseMap.remove(id);
        if (removedExpense == null) {
            throw new ExpenseNotFoundException(id);
        }
    }

    public Map<YearMonth, BigDecimal> totalsByMonth() {
        return expenseMap.values().stream().collect(Collectors.toMap((Expense e) -> YearMonth.from(e.getDate()), Expense::getAmount, BigDecimal::add, TreeMap::new));
    }

    private static CategoryStat toStat(Category category, List<Expense> expense) {
        BigDecimal total = expense.stream().map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CategoryStat(category, expense.size(), total);
    }

    public List<CategoryStat> summary() {
        return expenseMap.values().stream().collect(Collectors.groupingBy(Expense::getCategory)).entrySet().stream().map(entry -> toStat(entry.getKey(), entry.getValue())).sorted(BY_COUNT_DESC_THEN_NAME).toList();
    }

    private static Map<Category, BigDecimal> buildBudgets() {
        Map<Category, BigDecimal> categoryBudgetMap = new HashMap<>();
        categoryBudgetMap.put(Category.BILLS, new BigDecimal("2500.00"));
        categoryBudgetMap.put(Category.FOOD, new BigDecimal("6000.00"));
        categoryBudgetMap.put(Category.RENT, new BigDecimal("18000.00"));
        categoryBudgetMap.put(Category.SHOPPING, new BigDecimal("3000.00"));
        categoryBudgetMap.put(Category.TRAVEL, new BigDecimal("2000.00"));
        return categoryBudgetMap;
    }

    public Optional<BigDecimal> budgetFor(Category category) {
        return Optional.ofNullable(MONTHLY_BUDGETS.get(category));      // MONTHLY_BUDGETS.get(category) null ho sakta hai: of ya ofNullable?
    }

    public Map<Category, BigDecimal> spentInMonth(YearMonth yearMonth) {
        return expenseMap.values().stream().filter(e -> YearMonth.from(e.getDate()).equals(yearMonth)).collect(Collectors.toMap(Expense::getCategory, Expense::getAmount, BigDecimal::add));
    }

}
