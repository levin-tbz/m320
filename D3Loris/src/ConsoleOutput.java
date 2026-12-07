public class ConsoleOutput {
    public void printWelcome() {
        System.out.println("=== Aktuelle Wetterdaten ===");
    }

    public void printWeather(City city, WeatherData weather, String description, String recommendation) {
        String country = city.getCountry().isEmpty() ? "" : ", " + city.getCountry();
        System.out.println("\nWetter für " + city.getName() + country);
        System.out.printf("Temperatur: %.1f °C%n", weather.getTemperature());
        System.out.printf("Windgeschwindigkeit: %.1f km/h%n", weather.getWindSpeed());
        System.out.println("Wetterlage: " + description);
        System.out.println("Empfehlung: " + recommendation);
    }

    public void printError(String message) {
        System.out.println("Fehler: " + message);
    }
}
