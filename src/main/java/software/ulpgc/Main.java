package software.ulpgc;

import software.ulpgc.summary.DepartmentCounter;
import software.ulpgc.io.EmployeeLoader;
import software.ulpgc.io.SummaryWriter;
import software.ulpgc.io.TsvEmployeeLoader;

import java.io.*;
import java.net.URI;

public class Main {
    private static final String DATASET_FILE = "src/main/resources/employees.tsv";
    private static final String DATASET_URL = "https://raw.githubusercontent.com/sachin365123/CSV-files-for-Data-Science-and-Machine-Learning/refs/heads/main/Employee%20Dataset%20-%20TSV.txt";
    private static final String OUTPUT_FILE = "summary.txt";

    private static final EmployeeLoader loader = new TsvEmployeeLoader();
    private static final DepartmentCounter counter = new DepartmentCounter();
    private static final SummaryWriter writer = new SummaryWriter();

    static void main() {
        System.out.println("Input: File. Output: console");
        try (InputStream input = new FileInputStream(DATASET_FILE)) {
            process(input, System.out);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        System.out.println("Input: URL. Output: file");
        try (InputStream input = URI.create(DATASET_URL).toURL().openStream();
             OutputStream output = new FileOutputStream(OUTPUT_FILE)) {
            process(input, output);
            System.out.println("Summary written to " + OUTPUT_FILE);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void process(InputStream input, OutputStream output) throws IOException {
        writer.write(counter.countByDepartment(loader.load(input)), output);
    }
}