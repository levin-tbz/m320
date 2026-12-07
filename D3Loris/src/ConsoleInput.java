import java.util.Scanner;

public class ConsoleInput {
    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readCity() throws InvalidUserInputException {
        System.out.print("Stadt eingeben: ");
        String city = scanner.nextLine().trim();

        if (city.isEmpty()) {
            throw new InvalidUserInputException("Der Städtenamen darf nicht leer sein.");
        }
        if (!city.matches("[\\p{L} .'-]+")) {
            throw new InvalidUserInputException("Der Städtenamen darf keine Zahlen oder Sonderzeichen enthalten.");
        }
        if (city.length() > 100) {
            throw new InvalidUserInputException("Der Städtenamen ist zu lang.");
        }
        return city;
    }
}
