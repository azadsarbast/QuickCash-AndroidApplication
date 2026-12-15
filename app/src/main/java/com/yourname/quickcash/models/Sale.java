package com.yourname.quickcash.models;

public class Sale {
    private int id;
    private String transactionCode;
    private String dateTime;
    private double total;
    private String paymentMethod;
    private double amountReceived;
    private double changeReturned;

    public Sale() {
    }

    public Sale(int id, String transactionCode, String dateTime, double total, String paymentMethod, double amountReceived, double changeReturned) {
        this.id = id;
        this.transactionCode = transactionCode;
        this.dateTime = dateTime;
        this.total = total;
        this.paymentMethod = paymentMethod;
        this.amountReceived = amountReceived;
        this.changeReturned = changeReturned;
    }

    public Sale(String transactionCode, String dateTime, double total, String paymentMethod, double amountReceived, double changeReturned) {
        this.transactionCode = transactionCode;
        this.dateTime = dateTime;
        this.total = total;
        this.paymentMethod = paymentMethod;
        this.amountReceived = amountReceived;
        this.changeReturned = changeReturned;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTransactionCode() {
        return transactionCode;
    }

    public void setTransactionCode(String transactionCode) {
        this.transactionCode = transactionCode;
    }

    public String getDateTime() {
        return dateTime;
    }

    public void setDateTime(String dateTime) {
        this.dateTime = dateTime;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public double getAmountReceived() {
        return amountReceived;
    }

    public void setAmountReceived(double amountReceived) {
        this.amountReceived = amountReceived;
    }

    public double getChangeReturned() {
        return changeReturned;
    }

    public void setChangeReturned(double changeReturned) {
        this.changeReturned = changeReturned;
    }
}
