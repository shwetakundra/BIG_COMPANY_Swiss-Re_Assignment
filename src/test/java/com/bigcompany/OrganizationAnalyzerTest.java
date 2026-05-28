package com.bigcompany;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OrganizationAnalyzerTest {

    @Test
    void flagsUnderpaidManager() {
        // Manager earns 50000, sub earns 50000. avg = 50000, min should be 60000.
        // Manager is under by 10000.
        Map<Integer, Employee> map = new HashMap<>();
        map.put(1, new Employee(1, "Boss", "Person", 50_000, null));
        map.put(2, new Employee(2, "Worker", "One", 50_000, 1));

        Organization org = new Organization(map);
        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(org);

        List<SalaryIssue> under = analyzer.findUnderpaidManagers();
        assertEquals(1, under.size());
        assertEquals(1, under.get(0).getEmployee().getId());
        assertEquals(10_000, under.get(0).getAmount(), 0.001);

        assertTrue(analyzer.findOverpaidManagers().isEmpty());
    }

    @Test
    void flagsOverpaidManager() {
        // Manager earns 100000, sub earns 50000. avg = 50000, max allowed = 75000.
        // Manager is over by 25000.
        Map<Integer, Employee> map = new HashMap<>();
        map.put(1, new Employee(1, "Big", "Boss", 100_000, null));
        map.put(2, new Employee(2, "Small", "Fry", 50_000, 1));

        Organization org = new Organization(map);
        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(org);

        List<SalaryIssue> over = analyzer.findOverpaidManagers();
        assertEquals(1, over.size());
        assertEquals(25_000, over.get(0).getAmount(), 0.001);

        assertTrue(analyzer.findUnderpaidManagers().isEmpty());
    }

    @Test
    void managerExactlyAtBoundsIsFine() {
        // Two subs averaging 50000. Manager at 60000 (exactly +20%) and a sibling at 75000 (exactly +50%).
        // Both should pass.
        Map<Integer, Employee> map = new HashMap<>();
        map.put(1, new Employee(1, "Root", "Boss", 100_000, null));
        map.put(2, new Employee(2, "Mid", "Low", 60_000, 1));   // earns 1.20 * avg of its subs
        map.put(3, new Employee(3, "Mid", "High", 75_000, 1));  // earns 1.50 * avg of its subs

        // Subs of Mid Low: avg 50000
        map.put(4, new Employee(4, "A", "A", 40_000, 2));
        map.put(5, new Employee(5, "B", "B", 60_000, 2));

        // Subs of Mid High: avg 50000
        map.put(6, new Employee(6, "C", "C", 45_000, 3));
        map.put(7, new Employee(7, "D", "D", 55_000, 3));

        // Root has subs averaging (60000 + 75000) / 2 = 67500
        // Root min = 81000, max = 101250. Root at 100000 passes.

        Organization org = new Organization(map);
        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(org);

        assertTrue(analyzer.findUnderpaidManagers().isEmpty());
        assertTrue(analyzer.findOverpaidManagers().isEmpty());
    }

    @Test
    void flagsReportingLineTooLong() {
        // Chain CEO -> M1 -> M2 -> M3 -> M4 -> M5 -> Emp
        // Emp is at depth 6, that's 5 managers between Emp and CEO -> too long by 1.
        Map<Integer, Employee> map = new HashMap<>();
        map.put(0, new Employee(0, "CEO", "X", 100_000, null));
        // Use a flat salary so we don't trigger salary issues.
        for (int i = 1; i <= 6; i++) {
            Integer mgr = (i == 1) ? 0 : i - 1;
            map.put(i, new Employee(i, "Emp", String.valueOf(i), 50_000, mgr));
        }

        Organization org = new Organization(map);
        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(org);

        List<ReportingLineIssue> longs = analyzer.findLongReportingLines();
        assertEquals(1, longs.size());
        assertEquals(6, longs.get(0).getEmployee().getId());
        assertEquals(1, longs.get(0).getExcessLevels());
    }

    @Test
    void reportingLineExactlyAtLimitIsFine() {
        // Chain depth 5: CEO -> M1 -> M2 -> M3 -> M4 -> Emp.
        // 4 managers between Emp and CEO -> OK.
        Map<Integer, Employee> map = new HashMap<>();
        map.put(0, new Employee(0, "CEO", "X", 100_000, null));
        for (int i = 1; i <= 5; i++) {
            Integer mgr = (i == 1) ? 0 : i - 1;
            map.put(i, new Employee(i, "Emp", String.valueOf(i), 50_000, mgr));
        }

        Organization org = new Organization(map);
        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(org);

        assertTrue(analyzer.findLongReportingLines().isEmpty());
    }

    @Test
    void specSampleProducesExpectedFindings() {
        // The exact sample from the assignment.
        // Martin (45000) manages Alice (50000) -> should earn at least 60000. Under by 15000.
        Map<Integer, Employee> map = new HashMap<>();
        map.put(123, new Employee(123, "Joe", "Doe", 60_000, null));
        map.put(124, new Employee(124, "Martin", "Chekov", 45_000, 123));
        map.put(125, new Employee(125, "Bob", "Ronstad", 47_000, 123));
        map.put(300, new Employee(300, "Alice", "Hasacat", 50_000, 124));
        map.put(305, new Employee(305, "Brett", "Hardleaf", 34_000, 300));

        Organization org = new Organization(map);
        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(org);

        List<SalaryIssue> under = analyzer.findUnderpaidManagers();
        assertEquals(1, under.size());
        assertEquals(124, under.get(0).getEmployee().getId());
        assertEquals(15_000, under.get(0).getAmount(), 0.001);

        assertTrue(analyzer.findOverpaidManagers().isEmpty());
        assertTrue(analyzer.findLongReportingLines().isEmpty());
    }
}
