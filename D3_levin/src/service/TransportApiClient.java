package service;

import model.Departure;
import model.SearchRequest;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TransportApiClient {
    private static final String BASE_URL = "https://transport.opendata.ch/v1/stationboard";
    private static final DateTimeFormatter QUERY_DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);

    private final HttpClient httpClient;
    private final StationboardJsonParser parser;
    private final Clock clock;

    public TransportApiClient(HttpClient httpClient, StationboardJsonParser parser, Clock clock) {
        this.httpClient = httpClient;
        this.parser = parser;
        this.clock = clock;
    }

    public List<Departure> fetchDepartures(SearchRequest request) throws TransportApiException {
        URI uri = buildRequestUri(request);
        HttpRequest httpRequest = HttpRequest.newBuilder(uri)
                .timeout(REQUEST_TIMEOUT)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new TransportApiException("API request was interrupted.", e);
        } catch (IOException e) {
            throw new TransportApiException("Could not reach transport API: " + e.getMessage(), e);
        }

        if (response.statusCode() != 200) {
            throw new TransportApiException("Transport API returned HTTP status " + response.statusCode() + ".");
        }

        return parser.parseDepartures(response.body());
    }

    public LocalDateTime resolveQueryTime(SearchRequest request) {
        return LocalDateTime.now(clock).plusMinutes(request.timeOffsetMinutes());
    }

    private URI buildRequestUri(SearchRequest request) {
        String encodedStation = URLEncoder.encode(request.station(), StandardCharsets.UTF_8);
        StringBuilder url = new StringBuilder(BASE_URL)
                .append("?station=").append(encodedStation)
                .append("&limit=").append(request.limit());

        if (request.timeOffsetMinutes() != 0) {
            LocalDateTime targetTime = resolveQueryTime(request);
            String encodedDateTime = URLEncoder.encode(
                    targetTime.format(QUERY_DATE_TIME_FORMAT),
                    StandardCharsets.UTF_8
            );
            url.append("&datetime=").append(encodedDateTime);
        }

        return URI.create(url.toString());
    }
}
