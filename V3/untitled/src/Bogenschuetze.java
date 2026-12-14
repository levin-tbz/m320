public class Bogenschuetze extends Figur {
    public Bogenschuetze(String characterName) {
        super(characterName, new BogenVerhalten());
    }

    @Override
    public String getFigurTyp() {
        return "Bogenschuetze";
    }
}
