import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public final class CanvasApplication {
    private Canvas canvas;

    public static void main(String[] args) throws IOException {
        new CanvasApplication().run();
    }

    private void run() throws IOException {
        BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
        String command;
        while (true) {
            System.out.print("enter command: ");
            System.out.flush();
            command = input.readLine();
            if (command == null) break;
            if (command.trim().equals("Q")) break;
            try {
                execute(command);
            } catch (IllegalArgumentException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    private void execute(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) throw new IllegalArgumentException("Command cannot be empty");
        switch (parts[0]) {
            case "C":
                requireLength(parts, 3);
                canvas = new Canvas(parse(parts[1]), parse(parts[2]));
                printCanvas();
                break;
            case "L":
                requireCanvas(); requireLength(parts, 5);
                canvas.drawLine(parse(parts[1]), parse(parts[2]), parse(parts[3]), parse(parts[4]));
                printCanvas();
                break;
            case "R":
                requireCanvas(); requireLength(parts, 5);
                canvas.drawRectangle(parse(parts[1]), parse(parts[2]), parse(parts[3]), parse(parts[4]));
                printCanvas();
                break;
            case "B":
                requireCanvas(); requireLength(parts, 4);
                if (parts[3].length() != 1) throw new IllegalArgumentException("Colour must be one character");
                canvas.fill(parse(parts[1]), parse(parts[2]), parts[3].charAt(0));
                printCanvas();
                break;
            default: throw new IllegalArgumentException("Unknown command: " + parts[0]);
        }
    }

    private void printCanvas() { System.out.println(canvas); }
    private void requireCanvas() { if (canvas == null) throw new IllegalArgumentException("Create a canvas first"); }
    private static void requireLength(String[] parts, int expected) {
        if (parts.length != expected) throw new IllegalArgumentException("Invalid command arguments");
    }
    private static int parse(String value) {
        try { return Integer.parseInt(value); }
        catch (NumberFormatException exception) { throw new IllegalArgumentException("Coordinates and dimensions must be integers"); }
    }
}
