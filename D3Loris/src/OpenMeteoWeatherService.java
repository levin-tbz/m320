import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OpenMeteoWeatherService {
    private final HttpClient httpClient;

    public OpenMeteoWeatherService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public City resolveCity(String cityName) throws WeatherApiException {
        String encodedName = URLEncoder.encode(cityName, StandardCharsets.UTF_8);
        String url = "https://geocoding-api.open-meteo.com/v1/search"
                + "?name=" + encodedName + "&count=1&language=de&format=json";
        String json = sendGet(url);

        if (!json.contains("\"results\"")) {
            throw new WeatherApiException("Für '" + cityName + "' wurde keine Stadt gefunden.");
        }

        String name = findString(json, "\"name\":\"", "\"");
        String country = findString(json, "\"country\":\"", "\"");
        double latitude = findDouble(json, "\"latitude\":");
        double longitude = findDouble(json, "\"longitude\":");
        return new City(name, country, latitude, longitude);
    }

    public WeatherData getCurrentWeather(City city) throws WeatherApiException {
        String url = "https://api.open-meteo.com/v1/forecast"
                + "?latitude=" + city.getLatitude()
                + "&longitude=" + city.getLongitude()
                + "&current=temperature_2m,weather_code,wind_speed_10m";
        String json = sendGet(url);

        double temperature = findDouble(json, "\"temperature_2m\":");
        double windSpeed = findDouble(json, "\"wind_speed_10m\":");
        int weatherCode = (int) findDouble(json, "\"weather_code\":");
        return new WeatherData(temperature, windSpeed, weatherCode);
    }

    private String sendGet(String url) throws WeatherApiException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new WeatherApiException("Die Wetter-API antwortete mit HTTP " + response.statusCode() + ".");
            }
            return response.body();
        } catch (WeatherApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new WeatherApiException("Die Verbindung zur Wetter-API ist fehlgeschlagen.", exception);
        }
    }

    private String findString(String json, String startMarker, String endMarker) {
        int start = json.indexOf(startMarker);
        if (start < 0) {
            return "";
        }
        start += startMarker.length();
        int end = json.indexOf(endMarker, start);
        return end < 0 ? "" : json.substring(start, end);
    }

    private double findDouble(String json, String marker) throws WeatherApiException {
        Pattern pattern = Pattern.compile(Pattern.quote(marker) + "\\s*(-?[0-9]+(?:\\.[0-9]+)?)");
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            throw new WeatherApiException("Die Wetter-API lieferte ein unerwartetes Datenformat.");
        }
        return Double.parseDouble(matcher.group(1));
    }
}
