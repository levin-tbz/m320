public class DolchKrieger extends Figur {
    public DolchKrieger(String characterName) {
        super(characterName, new DolchVerhalten());
    }

    @Override
    public String getFigurTyp() {
        return "Dolch-Krieger";
    }
}
