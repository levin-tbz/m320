public abstract class Figur {
    private String characterName;
    private WaffenVerhalten waffenVerhalten;

    protected Figur(String characterName, WaffenVerhalten waffenVerhalten) {
        this.characterName = characterName;
        this.waffenVerhalten = waffenVerhalten;
    }

    public String getCharacterName() {
        return characterName;
    }

    public void setCharacterName(String characterName) {
        this.characterName = characterName;
    }

    public WaffenVerhalten getWaffenVerhalten() {
        return waffenVerhalten;
    }

    public void setWaffenVerhalten(WaffenVerhalten waffenVerhalten) {
        if (waffenVerhalten == null) {
            throw new IllegalArgumentException("WaffenVerhalten darf nicht null sein.");
        }
        this.waffenVerhalten = waffenVerhalten;
    }

    public String kaempfen() {
        return characterName + " " + waffenVerhalten.verwendeWaffe();
    }

    public abstract String getFigurTyp();
}
