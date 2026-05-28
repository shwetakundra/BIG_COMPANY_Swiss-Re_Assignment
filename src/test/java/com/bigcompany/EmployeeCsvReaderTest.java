package com.bigcompany;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeCsvReaderTest {

    @TempDir
    Path tmp;

    @Test
    void readsSampleFromSpec() throws Exception {
        Path csv = writeCsv(
            "Id,firstName,lastName,salary,managerId",
            "123,Joe,Doe,60000,",
            "124,Martin,Chekov,45000,123",
            "125,Bob,Ronstad,47000,123",
            "300,Alice,Hasacat,50000,124",
            "305,Brett,Hardleaf,34000,300"
        );

        Map<Integer, Employee> result = new EmployeeCsvReader().read(csv);

        assertEquals(5, result.size());

        Employee joe = result.get(123);
        assertNotNull(joe);
        assertEquals("Joe Doe", joe.getFullName());
        assertEquals(60000.0, joe.getSalary());
        assertNull(joe.getManagerId(), "CEO should not have a manager id");

        Employee brett = result.get(305);
        assertEquals(300, brett.getManagerId());
    }

    @Test
    void skipsBlankLines() throws Exception {
        Path csv = writeCsv(
            "Id,firstName,lastName,salary,managerId",
            "1,Ada,Lovelace,100000,",
            "",
            "2,Alan,Turing,80000,1"
        );

        Map<Integer, Employee> result = new EmployeeCsvReader().read(csv);
        assertEquals(2, result.size());
    }

    @Test
    void rejectsDuplicateIds() throws Exception {
        Path csv = writeCsv(
            "Id,firstName,lastName,salary,managerId",
            "1,Ada,Lovelace,100000,",
            "1,Alan,Turing,80000,"
        );

        assertThrows(IOException.class, () -> new EmployeeCsvReader().read(csv));
    }

    @Test
    void rejectsNonNumericSalary() throws Exception {
        Path csv = writeCsv(
            "Id,firstName,lastName,salary,managerId",
            "1,Ada,Lovelace,not-a-number,"
        );

        assertThrows(IOException.class, () -> new EmployeeCsvReader().read(csv));
    }

    private Path writeCsv(String... lines) throws Exception {
        Path file = tmp.resolve("employees.csv");
        Files.write(file, String.join("\n", lines).getBytes());
        return file;
    }
}
