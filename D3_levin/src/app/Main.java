package app;

import input.InputReader;
import logic.DelayFilterService;
import output.ResultPrinter;
import service.StationboardJsonParser;
import service.TransportApiClient;

import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            InputReader inputReader = new InputReader(scanner);
            HttpClient httpClient = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();
            StationboardJsonParser jsonParser = new StationboardJsonParser();
            TransportApiClient apiClient = new TransportApiClient(httpClient, jsonParser, Clock.systemDefaultZone());
            DelayFilterService filterService = new DelayFilterService();
            ResultPrinter resultPrinter = new ResultPrinter();

            App app = new App(inputReader, apiClient, filterService, resultPrinter);
            app.run();
        }
    }
}
