package com.chandan.ledger;

public class ExpenseNotFoundException extends LedgerException {

    private final long id;


    public ExpenseNotFoundException(long id) {
        super("no expense with id " + id);
        this.id = id;

    }

    public long getId() {
        return id;
    }
}
