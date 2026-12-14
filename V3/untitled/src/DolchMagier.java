public class DolchMagier extends Figur {
    public DolchMagier(String characterName) {
        super(characterName, new DolchVerhalten());
    }

    @Override
    public String getFigurTyp() {
        return "Dolch-Magier";
    }
}
