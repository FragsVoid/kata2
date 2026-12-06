package software.ulpgc.io;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class SummaryWriter {

    public void write(Map<String, Long> summary, OutputStream output) {
        PrintStream out = new PrintStream(output, false, StandardCharsets.UTF_8);

        if (summary.isEmpty()) {
            out.println("No employees found");
        } else {
            out.println("Empleados por departamento:");
            summary.forEach((department, count) -> out.println("  " + department + ": " + count));
        }

        out.flush();
    }
}
