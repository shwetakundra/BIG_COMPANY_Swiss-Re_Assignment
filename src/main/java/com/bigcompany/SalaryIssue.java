package com.bigcompany;

public class SalaryIssue {
    private final Employee employee;
    private final double amount;

    public SalaryIssue(Employee employee, double amount) {
        this.employee = employee;
        this.amount = amount;
    }

    public Employee getEmployee() {
        return employee;
    }

    public double getAmount() {
        return amount;
    }
}
