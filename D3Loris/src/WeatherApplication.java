import java.util.Scanner;

public class WeatherApplication {
    private final ConsoleInput input;
    private final ConsoleOutput output;
    private final OpenMeteoWeatherService weatherService;
    private final WeatherLogic weatherLogic;

    public WeatherApplication(
            ConsoleInput input,
            ConsoleOutput output,
            OpenMeteoWeatherService weatherService,
            WeatherLogic weatherLogic) {
        this.input = input;
        this.output = output;
        this.weatherService = weatherService;
        this.weatherLogic = weatherLogic;
    }

    public void run() {
        output.printWelcome();

        while (true) {
            try {
                String cityName = input.readCity();
                City city = weatherService.resolveCity(cityName);
                WeatherData weather = weatherService.getCurrentWeather(city);
                String description = weatherLogic.getWeatherDescription(weather.getWeatherCode());
                String recommendation = weatherLogic.getRecommendation(weather);
                output.printWeather(city, weather, description, recommendation);
                return;
            } catch (InvalidUserInputException exception) {
                output.printError(exception.getMessage());
            } catch (WeatherApiException exception) {
                output.printError(exception.getMessage());
                return;
            }
        }
    }

    public static WeatherApplication createDefault() {
        return new WeatherApplication(
                new ConsoleInput(new Scanner(System.in)),
                new ConsoleOutput(),
                new OpenMeteoWeatherService(),
                new WeatherLogic());
    }
}
