package com.bigcompany;

import java.util.ArrayList;
import java.util.List;

public class OrganizationAnalyzer {
    private static final double MIN_FACTOR = 1.20; // manager must earn at least 20% more than avg
    private static final double MAX_FACTOR = 1.50; // manager must not earn more than 50% more

    // "more than 4 managers between them and the CEO"
    // CEO depth = 0, employee at depth 5 has 4 managers between -> still OK.
    // Depth 6 means 5 managers in between -> reporting line too long.
    private static final int MAX_ALLOWED_DEPTH = 5;

    private final Organization org;

    public OrganizationAnalyzer(Organization org) {
        this.org = org;
    }

    public List<SalaryIssue> findUnderpaidManagers() {
        List<SalaryIssue> issues = new ArrayList<>();
        for (Employee e : org.getAllEmployees()) {
            if (!e.isManager()) continue;

            double avg = averageSubordinateSalary(e);
            double minExpected = avg * MIN_FACTOR;
            if (e.getSalary() < minExpected) {
                double shortfall = minExpected - e.getSalary();
                issues.add(new SalaryIssue(e, shortfall));
            }
        }
        return issues;
    }

    public List<SalaryIssue> findOverpaidManagers() {
        List<SalaryIssue> issues = new ArrayList<>();
        for (Employee e : org.getAllEmployees()) {
            if (!e.isManager()) continue;

            double avg = averageSubordinateSalary(e);
            double maxAllowed = avg * MAX_FACTOR;
            if (e.getSalary() > maxAllowed) {
                double excess = e.getSalary() - maxAllowed;
                issues.add(new SalaryIssue(e, excess));
            }
        }
        return issues;
    }

    public List<ReportingLineIssue> findLongReportingLines() {
        List<ReportingLineIssue> issues = new ArrayList<>();
        walkAndCollect(org.getCeo(), 0, issues);
        return issues;
    }

    private void walkAndCollect(Employee current, int depth, List<ReportingLineIssue> issues) {
        if (depth > MAX_ALLOWED_DEPTH) {
            int excess = depth - MAX_ALLOWED_DEPTH;
            issues.add(new ReportingLineIssue(current, excess));
        }
        for (Employee sub : current.getSubordinates()) {
            walkAndCollect(sub, depth + 1, issues);
        }
    }

    private double averageSubordinateSalary(Employee manager) {
        double total = 0;
        for (Employee sub : manager.getSubordinates()) {
            total += sub.getSalary();
        }
        return total / manager.getSubordinates().size();
    }
}
