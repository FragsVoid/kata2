package software.ulpgc;

import software.ulpgc.io.EmployeeLoader;
import software.ulpgc.io.InvalidRowException;
import software.ulpgc.io.SummaryWriter;
import software.ulpgc.io.TsvEmployeeLoader;
import software.ulpgc.summary.DepartmentCounter;

import java.io.*;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.charset.StandardCharsets;

public class Main {

    private static final String DATASET_FILE = "src/main/resources/employees.tsv";
    private static final String DATASET_RESOURCE = "/employees.tsv";
    private static final String OUTPUT_FILE = "summary.txt";
    private static final String DATASET_URL = "https://raw.githubusercontent.com/sachin365123/CSV-files-for-Data-Science-and-Machine-Learning/refs/heads/main/Employee%20Dataset%20-%20TSV.txt";
    private static final String OUTPUT_FILE_URL = "url_summary.txt";

    private static final EmployeeLoader loader = new TsvEmployeeLoader();
    private static final DepartmentCounter counter = new DepartmentCounter();
    private static final SummaryWriter writer = new SummaryWriter();

    static void main() {
        System.out.println("Input: Resource. Output: console");
        try (InputStream input = Main.class.getResourceAsStream(DATASET_RESOURCE)) {
            if (input == null) {
                System.err.println("Resource not found: " + DATASET_RESOURCE);
            } else {
                process(input, System.out);
            }
        } catch (IOException | InvalidRowException e) {
            System.err.println("Error reading resource: " + e.getMessage());
        }

        System.out.println("Input: File. Output: memory");
        try (InputStream input = new FileInputStream(DATASET_FILE)) {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            process(input, output);
            System.out.println("Summary in memory (" + output.size() + " bytes):");
            System.out.print(output.toString(StandardCharsets.UTF_8));
        } catch (FileNotFoundException e) {
            System.err.println("File not found: " + DATASET_FILE);
        } catch (IOException | InvalidRowException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }

        System.out.println("Input: File. Output: file");
        try (InputStream input = new FileInputStream(DATASET_FILE);
             OutputStream output = new FileOutputStream(OUTPUT_FILE)) {
            process(input, output);
            System.out.println("Summary written to " + OUTPUT_FILE);
        } catch (FileNotFoundException e) {
            System.err.println("File not found: " + e.getMessage());
        } catch (IOException | InvalidRowException e) {
            System.err.println("Error writing summary: " + e.getMessage());
        }

        System.out.println("Input: URL. Output: file");
        try (InputStream inputStream = URI.create(DATASET_URL).toURL().openStream();
             OutputStream outputStream = new FileOutputStream(OUTPUT_FILE_URL)) {

            process(inputStream, outputStream);
            System.out.println("Summary written to " + OUTPUT_FILE_URL);

        } catch (IOException | InvalidRowException e) {
            System.err.println("Error reading URL: " + e.getMessage());
        }

    }

    private static void process(InputStream input, OutputStream output) throws IOException {
        writer.write(counter.countByDepartment(loader.load(input)), output);
    }
}