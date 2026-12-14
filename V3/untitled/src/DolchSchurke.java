public class DolchSchurke extends Figur {
    public DolchSchurke(String characterName) {
        super(characterName, new DolchVerhalten());
    }

    @Override
    public String getFigurTyp() {
        return "Dolch-Schurke";
    }
}
