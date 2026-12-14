public class AxtMagier extends Figur {
    public AxtMagier(String characterName) {
        super(characterName, new AxtVerhalten());
    }

    @Override
    public String getFigurTyp() {
        return "Axt-Magier";
    }
}
