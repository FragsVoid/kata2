package software.ulpgc.summary;

import software.ulpgc.model.Employee;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class DepartmentCounter {
    public Map<String, Long> countByDepartment(List<Employee> employees) {
        return employees.stream().collect(Collectors.groupingBy(Employee::department, TreeMap::new, Collectors.counting()));
    }
}
