public class AxtSchurke extends Figur {
    public AxtSchurke(String characterName) {
        super(characterName, new AxtVerhalten());
    }

    @Override
    public String getFigurTyp() {
        return "Axt-Schurke";
    }
}
