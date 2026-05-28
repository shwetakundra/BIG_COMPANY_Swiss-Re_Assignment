package com.bigcompany;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("Usage: java -jar org-analyzer.jar <path-to-employees.csv>");
            System.exit(1);
        }

        Path csvPath = Paths.get(args[0]);

        EmployeeCsvReader reader = new EmployeeCsvReader();
        Map<Integer, Employee> employees = reader.read(csvPath);

        Organization org = new Organization(employees);
        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(org);

        printUnderpaid(analyzer.findUnderpaidManagers());
        System.out.println();
        printOverpaid(analyzer.findOverpaidManagers());
        System.out.println();
        printLongReportingLines(analyzer.findLongReportingLines());
    }

    private static void printUnderpaid(List<SalaryIssue> issues) {
        System.out.println("Managers earning LESS than they should:");
        if (issues.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (SalaryIssue s : issues) {
            System.out.printf(Locale.US,
                "  %s (id=%d) - under by %.2f%n",
                s.getEmployee().getFullName(),
                s.getEmployee().getId(),
                s.getAmount());
        }
    }

    private static void printOverpaid(List<SalaryIssue> issues) {
        System.out.println("Managers earning MORE than they should:");
        if (issues.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (SalaryIssue s : issues) {
            System.out.printf(Locale.US,
                "  %s (id=%d) - over by %.2f%n",
                s.getEmployee().getFullName(),
                s.getEmployee().getId(),
                s.getAmount());
        }
    }

    private static void printLongReportingLines(List<ReportingLineIssue> issues) {
        System.out.println("Employees with reporting line too long:");
        if (issues.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (ReportingLineIssue r : issues) {
            System.out.printf(Locale.US,
                "  %s (id=%d) - too long by %d level(s)%n",
                r.getEmployee().getFullName(),
                r.getEmployee().getId(),
                r.getExcessLevels());
        }
    }
}
