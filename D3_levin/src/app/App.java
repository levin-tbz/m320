package app;

import input.InputReader;
import input.InvalidInputException;
import logic.DelayFilterService;
import model.DelayReport;
import model.Departure;
import model.SearchRequest;
import output.ResultPrinter;
import service.TransportApiClient;
import service.TransportApiException;

import java.time.LocalDateTime;
import java.util.List;

public class App {
    private final InputReader inputReader;
    private final TransportApiClient transportApiClient;
    private final DelayFilterService delayFilterService;
    private final ResultPrinter resultPrinter;

    public App(
            InputReader inputReader,
            TransportApiClient transportApiClient,
            DelayFilterService delayFilterService,
            ResultPrinter resultPrinter
    ) {
        this.inputReader = inputReader;
        this.transportApiClient = transportApiClient;
        this.delayFilterService = delayFilterService;
        this.resultPrinter = resultPrinter;
    }

    public void run() {
        resultPrinter.printWelcome();
        boolean running = true;
        while (running) {
            try {
                SearchRequest request = inputReader.readSearchRequest();
                LocalDateTime queryTime = transportApiClient.resolveQueryTime(request);
                List<Departure> departures = transportApiClient.fetchDepartures(request);
                DelayReport report = delayFilterService.analyze(departures, request.maxDelayMinutes());
                resultPrinter.printReport(request, queryTime, report);
            } catch (InvalidInputException e) {
                resultPrinter.printError("Invalid input", e.getMessage());
            } catch (TransportApiException e) {
                resultPrinter.printError("API error", e.getMessage());
            }
            System.out.println();
            running = inputReader.askContinue();
        }
    }
}
