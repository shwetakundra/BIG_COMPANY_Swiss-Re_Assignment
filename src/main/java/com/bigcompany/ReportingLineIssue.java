package com.bigcompany;

public class ReportingLineIssue {
    private final Employee employee;
    private final int excessLevels;

    public ReportingLineIssue(Employee employee, int excessLevels) {
        this.employee = employee;
        this.excessLevels = excessLevels;
    }

    public Employee getEmployee() {
        return employee;
    }

    public int getExcessLevels() {
        return excessLevels;
    }
}
