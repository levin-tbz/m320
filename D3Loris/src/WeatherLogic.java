public class WeatherLogic {
    public String getWeatherDescription(int weatherCode) {
        if (weatherCode == 0) {
            return "klarer Himmel";
        }
        if (weatherCode <= 3) {
            return "überwiegend heiter bis bewölkt";
        }
        if (weatherCode <= 48) {
            return "Nebel";
        }
        if (weatherCode <= 57) {
            return "Nieselregen";
        }
        if (weatherCode <= 67) {
            return "Regen";
        }
        if (weatherCode <= 77) {
            return "Schnee";
        }
        if (weatherCode <= 82) {
            return "Regenschauer";
        }
        if (weatherCode <= 86) {
            return "Schneeschauer";
        }
        return "Gewitter";
    }

    public String getRecommendation(WeatherData weather) {
        if (weather.getTemperature() < 5) {
            return "Warme Jacke, Mütze und eventuell Handschuhe.";
        }
        if (weather.getWeatherCode() >= 51 && weather.getWeatherCode() <= 82) {
            return "Kleide dich warm genug ein und nehme einen Regenschirm mit.";
        }
        if (weather.getTemperature() < 15) {
            return "Eine leichte Jacke ist sinnvoll.";
        }
        if (weather.getTemperature() >= 25) {
            return "Leichte Kleidung und genügend Wasser mitnehmen.";
        }
        return "Leichte Kleidung reicht normalerweise aus.";
    }
}
