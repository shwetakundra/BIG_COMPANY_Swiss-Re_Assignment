package com.bigcompany;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class EmployeeCsvReader {
    public Map<Integer, Employee> read(Path csvPath) throws IOException {
        Map<Integer, Employee> employees = new HashMap<>();

        try (BufferedReader br = Files.newBufferedReader(csvPath)) {
            String header = br.readLine();
            if (header == null) {
                throw new IOException("CSV file is empty: " + csvPath);
            }

            String line;
            int lineNumber = 1;
            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) continue;

                Employee e = parseLine(line, lineNumber);
                if (employees.containsKey(e.getId())) {
                    throw new IOException("Duplicate employee id on line " + lineNumber + ": " + e.getId());
                }
                employees.put(e.getId(), e);
            }
        }

        return employees;
    }

    private Employee parseLine(String line, int lineNumber) throws IOException {
        // Format is fixed and simple, no quoted fields to worry about
        String[] parts = line.split(",", -1);
        if (parts.length < 4 || parts.length > 5) {
            throw new IOException("Bad row on line " + lineNumber + ": " + line);
        }

        try {
            int id = Integer.parseInt(parts[0].trim());
            String first = parts[1].trim();
            String last = parts[2].trim();
            double salary = Double.parseDouble(parts[3].trim());

            Integer managerId = null;
            if (parts.length == 5 && !parts[4].trim().isEmpty()) {
                managerId = Integer.parseInt(parts[4].trim());
            }

            return new Employee(id, first, last, salary, managerId);
        } catch (NumberFormatException nfe) {
            throw new IOException("Could not parse numeric field on line " + lineNumber + ": " + line, nfe);
        }
    }
}
