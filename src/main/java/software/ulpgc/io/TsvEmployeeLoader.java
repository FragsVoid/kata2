package software.ulpgc.io;

import software.ulpgc.model.Employee;
import software.ulpgc.model.Gender;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class TsvEmployeeLoader implements EmployeeLoader {

    public static final String SEPARATOR = "\t";

    @Override
    public List<Employee> load(InputStream inputStream) throws IOException {
        List<String> lines = new InputStreamReader(inputStream, StandardCharsets.UTF_8).readAllLines();
        List<Employee> employees = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).isBlank()) continue;

            employees.add(toEmployee(lines.get(i), i + 1));
        }
        return employees;
    }

    private Employee toEmployee(String line, int lineNumber) {
        String[] fields = line.split(SEPARATOR, -1);

        try {
            return new Employee(
                    fields[0],
                    Integer.parseInt(fields[1].trim()),
                    fields[3],
                    Gender.getGender(fields[5]),
                    Integer.parseInt(fields[7].trim())
            );
        } catch (ArrayIndexOutOfBoundsException | IllegalArgumentException e) {
            throw new InvalidRowException(lineNumber, line);
        }
    }
}