package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * A monthly spending limit for one expense category.
 *
 * The spent amount and the status are CALCULATED dynamically every time a budget
 * is read from the database, never stored, guaranteeing that they can never go out of sync.
 *
 * Uses BigDecimal for exact currency arithmetic (avoiding floating-point inaccuracies).
 */
public class Budget {

    /** Spending at or above 80% (0.80) of the budget raises a warning. */
    public static final BigDecimal WARNING_THRESHOLD = new BigDecimal("0.80");

    public static final String STATUS_WITHIN  = "Within Budget";
    public static final String STATUS_WARNING = "Warning";
    public static final String STATUS_REACHED = "Budget Reached";
    public static final String STATUS_OVER    = "Over Budget";

    private int budgetId;
    private int userId;
    private int categoryId;
    private BigDecimal amount;
    private int month;
    private int year;

    private BigDecimal spentAmount;
    private String categoryName;

    public Budget() {
        this.amount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.spentAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public Budget(int budgetId, int userId, int categoryId, BigDecimal amount,
                  int month, int year) {
        this.budgetId = budgetId;
        this.userId = userId;
        this.categoryId = categoryId;
        this.amount = amount != null ? amount.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.month = month;
        this.year = year;
        this.spentAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public int getBudgetId() {
        return budgetId;
    }

    public void setBudgetId(int budgetId) {
        this.budgetId = budgetId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public BigDecimal getAmount() {
        return amount != null ? amount : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount != null ? amount.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public BigDecimal getSpentAmount() {
        return spentAmount != null ? spentAmount : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public void setSpentAmount(BigDecimal spentAmount) {
        this.spentAmount = spentAmount != null ? spentAmount.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    /** Budget minus what has been spent. May be negative when over budget. */
    public BigDecimal getRemaining() {
        return getAmount().subtract(getSpentAmount()).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Exact status calculation using BigDecimal compareTo:
     *   spent &gt; amount              → Over Budget
     *   spent == amount               → Budget Reached
     *   spent ≥ 80% of amount         → Warning
     *   otherwise                     → Within Budget
     */
    public String getStatus() {
        BigDecimal amt = getAmount();
        BigDecimal spent = getSpentAmount();

        if (spent.compareTo(amt) > 0) {
            return STATUS_OVER;
        }
        if (spent.compareTo(amt) == 0 && amt.compareTo(BigDecimal.ZERO) > 0) {
            return STATUS_REACHED;
        }
        BigDecimal warningThreshold = amt.multiply(WARNING_THRESHOLD).setScale(2, RoundingMode.HALF_UP);
        if (spent.compareTo(warningThreshold) >= 0 && amt.compareTo(BigDecimal.ZERO) > 0) {
            return STATUS_WARNING;
        }
        return STATUS_WITHIN;
    }
}
