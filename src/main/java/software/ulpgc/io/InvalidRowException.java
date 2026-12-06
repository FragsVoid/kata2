package software.ulpgc.io;

public class InvalidRowException extends RuntimeException {
    public InvalidRowException(int lineNumber, String line) {
        super("Row " + lineNumber + " is malformed: '" + line + "'");
    }
}
