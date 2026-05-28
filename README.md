# BIG COMPANY - Org Analyzer

Reads an employee CSV and reports three things:

1. Managers earning less than they should (less than 1.2x the average salary of their direct subordinates)
2. Managers earning more than they should (more than 1.5x the average salary of their direct subordinates)
3. Employees with a reporting line that is too long (more than 4 managers between them and the CEO)

## Requirements

- Java 8 or higher
- Maven 3.x

## Build

```
mvn clean package
```

## Run

```
java -cp target/org-analyzer-1.0.0.jar com.bigcompany.Main path/to/employees.csv
```

## CSV format

```
Id,firstName,lastName,salary,managerId
123,Joe,Doe,60000,
124,Martin,Chekov,45000,123
...
```

The CEO is the row with an empty `managerId`.

## Tests

```
mvn test
```

## Assumptions

- The CSV is well-formed: comma-separated, no quoted fields, one CEO.
- Up to 1000 rows as per the spec - everything is kept in memory.
- Salary stored as a double. For real money you'd want BigDecimal, but the file uses plain integers and tolerances are coarse, so double is fine here.
- "More than 4 managers between employee and CEO" is interpreted as: depth from CEO > 5. So an employee at depth 6 (5 intermediate managers) is flagged with excess 1.
