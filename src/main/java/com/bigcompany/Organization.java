package com.bigcompany;

import java.util.Collection;
import java.util.Map;

public class Organization {
    private final Map<Integer, Employee> employees;
    private final Employee ceo;

    public Organization(Map<Integer, Employee> employees) {
        this.employees = employees;
        this.ceo = buildHierarchy();
    }

    private Employee buildHierarchy() {
        Employee foundCeo = null;

        for (Employee e : employees.values()) {
            Integer mgrId = e.getManagerId();
            if (mgrId == null) {
                if (foundCeo != null) {
                    throw new IllegalStateException(
                        "More than one CEO found (employees without managerId): "
                            + foundCeo.getId() + " and " + e.getId());
                }
                foundCeo = e;
            } else {
                Employee manager = employees.get(mgrId);
                if (manager == null) {
                    throw new IllegalStateException(
                        "Employee " + e.getId() + " references unknown manager " + mgrId);
                }
                manager.getSubordinates().add(e);
            }
        }

        if (foundCeo == null) {
            throw new IllegalStateException("No CEO found in input (no employee with empty managerId)");
        }
        return foundCeo;
    }

    public Employee getCeo() {
        return ceo;
    }

    public Collection<Employee> getAllEmployees() {
        return employees.values();
    }
}
