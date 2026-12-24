package com.example.expensetracker;

public class Transaction {
    private long id;
    private String title;
    private long amountKopecks;
    private String type;
    private long createdAt;

    public Transaction(long id, String title,
                       long amountKopecks,
                       String type, long createdAt) {
        this.id = id;
        this.title = title;
        this.amountKopecks = amountKopecks;
        this.type = type;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public long getAmountKopecks() {
        return amountKopecks;
    }

    public String getType() {
        return type;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setId(long id) {
        this.id = id;
    }
}
