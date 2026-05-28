package com.bigcompany;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OrganizationTest {

    @Test
    void buildsTreeFromFlatMap() {
        Map<Integer, Employee> map = new HashMap<>();
        map.put(1, new Employee(1, "Ceo", "X", 100_000, null));
        map.put(2, new Employee(2, "Sub", "A", 50_000, 1));
        map.put(3, new Employee(3, "Sub", "B", 60_000, 1));

        Organization org = new Organization(map);

        assertEquals(1, org.getCeo().getId());
        assertEquals(2, org.getCeo().getSubordinates().size());
    }

    @Test
    void throwsWhenNoCeo() {
        Map<Integer, Employee> map = new HashMap<>();
        // Both reference each other - no root. (Cycle, but the cycle case manifests as "no CEO".)
        map.put(1, new Employee(1, "A", "A", 50_000, 2));
        map.put(2, new Employee(2, "B", "B", 50_000, 1));

        assertThrows(IllegalStateException.class, () -> new Organization(map));
    }

    @Test
    void throwsWhenMultipleCeos() {
        Map<Integer, Employee> map = new HashMap<>();
        map.put(1, new Employee(1, "A", "A", 50_000, null));
        map.put(2, new Employee(2, "B", "B", 50_000, null));

        assertThrows(IllegalStateException.class, () -> new Organization(map));
    }

    @Test
    void throwsWhenManagerIdMissing() {
        Map<Integer, Employee> map = new HashMap<>();
        map.put(1, new Employee(1, "Ceo", "X", 100_000, null));
        map.put(2, new Employee(2, "Orphan", "Y", 50_000, 999));

        assertThrows(IllegalStateException.class, () -> new Organization(map));
    }
}
