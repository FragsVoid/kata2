package software.ulpgc.io;

import software.ulpgc.model.Employee;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public interface EmployeeLoader {
    List<Employee> load(InputStream inputStream) throws IOException;
}
