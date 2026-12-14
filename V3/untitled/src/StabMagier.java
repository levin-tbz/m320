public class StabMagier extends Figur {
    public StabMagier(String characterName) {
        super(characterName, new StabVerhalten());
    }

    @Override
    public String getFigurTyp() {
        return "Stab-Magier";
    }
}
