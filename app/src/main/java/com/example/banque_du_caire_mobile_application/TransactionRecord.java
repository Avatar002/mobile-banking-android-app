package com.example.banque_du_caire_mobile_application;

/**
 * Represents a financial transaction record in the application.
 * This class is immutable to ensure thread safety and data consistency.
 */
public final class TransactionRecord {
    private final String date;
    private final String reason;
    private final double amount;

    /**
     * Creates a new transaction record with the specified details.
     *
     * @param date The date of the transaction in "dd MMM yyyy" format
     * @param reason The reason or description of the transaction
     * @param amount The amount of the transaction in EGP
     */
    public TransactionRecord(String date, String reason, double amount) {
        this.date = date;
        this.reason = reason;
        this.amount = amount;
    }

    /**
     * Gets the date of the transaction.
     *
     * @return The transaction date
     */
    public String getDate() {
        return date;
    }

    /**
     * Gets the reason or description of the transaction.
     *
     * @return The transaction reason
     */
    public String getReason() {
        return reason;
    }

    /**
     * Gets the amount of the transaction.
     *
     * @return The transaction amount in EGP
     */
    public double getAmount() {
        return amount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TransactionRecord that = (TransactionRecord) o;
        return Double.compare(that.amount, amount) == 0 &&
               date.equals(that.date) &&
               reason.equals(that.reason);
    }

    @Override
    public int hashCode() {
        int result = 17;
        result = 31 * result + date.hashCode();
        result = 31 * result + reason.hashCode();
        long temp = Double.doubleToLongBits(amount);
        result = 31 * result + (int) (temp ^ (temp >>> 32));
        return result;
    }
} 