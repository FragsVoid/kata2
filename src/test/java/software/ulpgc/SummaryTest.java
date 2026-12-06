package software.ulpgc;

import org.junit.jupiter.api.Test;
import software.ulpgc.io.InvalidRowException;
import software.ulpgc.io.SummaryWriter;
import software.ulpgc.io.TsvEmployeeLoader;
import software.ulpgc.summary.DepartmentCounter;

import java.io.*;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class SummaryTest {
    private static final String HEADER = "Name\tAge\tLWD\tDepartment\tEducation\tGender\tStatus\tIncome\n";
    private static final String ANA = "Ana\t30\tx\tSales\tx\tFemale\tx\t1000\n";
    private static final String LUIS = "Luis\t40\tx\tR&D\tx\tMale\tx\t2000\n";
    private static final String EVA = "Eva\t35\tx\tSales\tx\t\tx\t1500\n";

    private String summarize(String data) throws IOException {
        InputStream input = new ByteArrayInputStream(data.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        new SummaryWriter().write(new DepartmentCounter().countByDepartment(new TsvEmployeeLoader().load(input)), output);
        return output.toString(StandardCharsets.UTF_8);
    }

    @Test
    void countsEmployeesPerDepartment() throws IOException {
        String summary = summarize(HEADER + ANA + LUIS + EVA);
        assertTrue(summary.contains("Sales: 2"));
        assertTrue(summary.contains("R&D: 1"));
    }

    @Test
    void emptyInputGivesNoEmployeesMessage() throws IOException {
        assertTrue(summarize("").contains("No employees found"));
    }

    @Test
    void malformedRowThrowsClearError() {
        InvalidRowException e = assertThrows(InvalidRowException.class,
                () -> summarize(HEADER + "Pepe\tabc\tx\tSales\n"));
        assertTrue(e.getMessage().contains("Row 2"));
    }

    @Test
    void summaryDoesNotDependOnRowOrder() throws IOException {
        assertEquals(summarize(HEADER + ANA + LUIS + EVA), summarize(HEADER + EVA + LUIS + ANA));
    }
}