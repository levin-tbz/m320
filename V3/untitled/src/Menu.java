import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Menu {
    private final Scanner scanner = new Scanner(System.in);
    private final List<Figur> figuren = new ArrayList<>();

    public void starten() {
        figuren.add(new AxtKrieger("Aragorn"));
        figuren.add(new DolchKrieger("Rufus"));
        figuren.add(new AxtMagier("Grom"));
        figuren.add(new StabMagier("Merlin"));
        figuren.add(new DolchMagier("Elara"));
        figuren.add(new AxtSchurke("Krag"));
        figuren.add(new DolchSchurke("Vex"));
        figuren.add(new Bogenschuetze("Legolas"));

        boolean beendet = false;
        while (!beendet) {
            zeigeMenu();
            String eingabe = scanner.nextLine().trim();

            switch (eingabe) {
                case "1" -> listeFigurenAusgeben();
                case "2" -> waffenVerhaltenAendern();
                case "3" -> beende();
                default -> System.out.println("Ungueltige Auswahl.");
            }
        }
    }

    private void zeigeMenu() {
        System.out.println("\n=== Figuren-Menue ===");
        System.out.println("1. Liste der Figuren anzeigen");
        System.out.println("2. Waffen-Verhalten einer Figur auswaehlen");
        System.out.println("3. Beenden");
        System.out.print("> ");
    }

    private void listeFigurenAusgeben() {
        System.out.println("\n--- Figuren ---");
        for (int i = 0; i < figuren.size(); i++) {
            Figur figur = figuren.get(i);
            System.out.println((i + 1) + ". " + figur.getFigurTyp()
                    + ": " + figur.kaempfen());
        }
    }

    private void waffenVerhaltenAendern() {
        listeFigurenAusgeben();
        System.out.print("Figur-Nr. waehlen: ");
        Integer figurIndex = leseZahl();
        if (figurIndex == null || figurIndex < 1 || figurIndex > figuren.size()) {
            System.out.println("Ungueltige Figur.");
            return;
        }

        System.out.println("1. Axt");
        System.out.println("2. Dolch");
        System.out.println("3. Zauberstab");
        System.out.println("4. Bogen");
        System.out.print("Waffe waehlen: ");
        Integer waffenIndex = leseZahl();

        WaffenVerhalten neuesVerhalten = switch (waffenIndex == null ? -1 : waffenIndex) {
            case 1 -> new AxtVerhalten();
            case 2 -> new DolchVerhalten();
            case 3 -> new StabVerhalten();
            case 4 -> new BogenVerhalten();
            default -> null;
        };

        if (neuesVerhalten == null) {
            System.out.println("Ungueltige Waffe.");
            return;
        }

        Figur figur = figuren.get(figurIndex - 1);
        figur.setWaffenVerhalten(neuesVerhalten);
        System.out.println(figur.kaempfen());
    }

    private Integer leseZahl() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private void beende() {
        System.out.println("Programm beendet.");
        System.exit(0);
    }
}
