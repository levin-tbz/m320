public class AxtKrieger extends Figur {
    public AxtKrieger(String characterName) {
        super(characterName, new AxtVerhalten());
    }

    @Override
    public String getFigurTyp() {
        return "Axt-Krieger";
    }
}
