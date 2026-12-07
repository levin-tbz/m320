package input;

import model.SearchRequest;

import java.util.Scanner;
import java.util.regex.Pattern;

public class InputReader {
    private static final int MIN_STATION_LENGTH = 2;
    private static final int MAX_STATION_LENGTH = 80;
    private static final int MIN_LIMIT = 1;
    private static final int MAX_LIMIT = 40;
    private static final int MIN_DELAY = 0;
    private static final int MAX_DELAY = 180;
    private static final int MIN_TIME_OFFSET = -1440;
    private static final int MAX_TIME_OFFSET = 1440;
    private static final Pattern STATION_PATTERN = Pattern.compile("[\\p{L}\\p{N} .,'/-]+");

    private final Scanner scanner;

    public InputReader(Scanner scanner) {
        this.scanner = scanner;
    }

    public SearchRequest readSearchRequest() throws InvalidInputException {
        String station = readStation();
        int limit = readLimit();
        int maxDelayMinutes = readMaxDelayMinutes();
        int timeOffsetMinutes = readTimeOffsetMinutes();
        return new SearchRequest(station, limit, maxDelayMinutes, timeOffsetMinutes);
    }

    public boolean askContinue() {
        System.out.print("Run another check? (y/n): ");
        if (!scanner.hasNextLine()) {
            return false;
        }
        String answer = scanner.nextLine().trim().toLowerCase();
        return answer.equals("y") || answer.equals("yes") || answer.equals("j") || answer.equals("ja");
    }

    private String readStation() throws InvalidInputException {
        System.out.print("Station name (e.g. Zurich HB, Bern, Basel SBB): ");
        String raw = readLineOrThrow("Station name is required.");
        String station = raw.trim();
        if (station.isEmpty()) {
            throw new InvalidInputException("Station name must not be empty.");
        }
        if (station.length() < MIN_STATION_LENGTH || station.length() > MAX_STATION_LENGTH) {
            throw new InvalidInputException(
                    "Station name length must be between " + MIN_STATION_LENGTH + " and " + MAX_STATION_LENGTH + " characters."
            );
        }
        if (!STATION_PATTERN.matcher(station).matches()) {
            throw new InvalidInputException("Station name contains invalid characters.");
        }
        return station;
    }

    private int readLimit() throws InvalidInputException {
        System.out.print("Number of departures to fetch (" + MIN_LIMIT + "-" + MAX_LIMIT + "): ");
        String raw = readLineOrThrow("Departure limit is required.");
        int limit = parseInt(raw, "Departure limit");
        if (limit < MIN_LIMIT || limit > MAX_LIMIT) {
            throw new InvalidInputException(
                    "Departure limit must be between " + MIN_LIMIT + " and " + MAX_LIMIT + "."
            );
        }
        return limit;
    }

    private int readMaxDelayMinutes() throws InvalidInputException {
        System.out.print("Maximum delay in minutes (" + MIN_DELAY + "-" + MAX_DELAY + "): ");
        String raw = readLineOrThrow("Maximum delay is required.");
        int maxDelay = parseInt(raw, "Maximum delay");
        if (maxDelay < MIN_DELAY || maxDelay > MAX_DELAY) {
            throw new InvalidInputException(
                    "Maximum delay must be between " + MIN_DELAY + " and " + MAX_DELAY + " minutes."
            );
        }
        return maxDelay;
    }

    private int readTimeOffsetMinutes() throws InvalidInputException {
        System.out.print("Time offset from now in minutes (" + MIN_TIME_OFFSET + " to " + MAX_TIME_OFFSET + ", blank for 0): ");
        if (!scanner.hasNextLine()) {
            return 0;
        }
        String raw = scanner.nextLine().trim();
        if (raw.isEmpty()) {
            return 0;
        }
        int offset = parseInt(raw, "Time offset");
        if (offset < MIN_TIME_OFFSET || offset > MAX_TIME_OFFSET) {
            throw new InvalidInputException(
                    "Time offset must be between " + MIN_TIME_OFFSET + " and " + MAX_TIME_OFFSET + " minutes."
            );
        }
        return offset;
    }

    private String readLineOrThrow(String message) throws InvalidInputException {
        if (!scanner.hasNextLine()) {
            throw new InvalidInputException(message);
        }
        return scanner.nextLine();
    }

    private int parseInt(String raw, String fieldName) throws InvalidInputException {
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException(fieldName + " must be a whole number.");
        }
    }
}
