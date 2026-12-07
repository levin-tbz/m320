package output;

import model.DelayReport;
import model.Departure;
import model.SearchRequest;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ResultPrinter {
    private static final DateTimeFormatter QUERY_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter DEPARTURE_TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    public void printWelcome() {
        System.out.println("=== Train Delay Checker ===");
    }

    public void printReport(SearchRequest request, LocalDateTime queryTime, DelayReport report) {
        System.out.println();
        System.out.println("Station:       " + request.station());
        System.out.println("Query time:    " + queryTime.format(QUERY_TIME_FORMAT) + " (" + formatOffset(request.timeOffsetMinutes()) + ")");
        System.out.println("Max allowed:   " + request.maxDelayMinutes() + " min");
        System.out.println("Fetched:       " + report.totalFetched());
        System.out.println("Matching:      " + report.matchingCount());
        System.out.println("Delayed (>0):  " + report.delayedCount());
        System.out.println("Cancelled:     " + report.cancelledCount());
        System.out.printf(Locale.US, "Avg delay:     %.1f min%n", report.averageDelayMinutes());
        System.out.println("Max delay:     " + report.maxDelayMinutes() + " min");
        System.out.println();

        if (report.matchingDepartures().isEmpty()) {
            System.out.println("No departures matched the criteria.");
            return;
        }

        System.out.printf("%-7s %-10s %-28s %-10s %-10s %-10s%n", "Time", "Line", "Destination", "Platform", "Delay", "Status");
        System.out.println("--------------------------------------------------------------------------------");
        for (Departure departure : report.matchingDepartures()) {
            String timeText = departure.scheduledDeparture() == null
                    ? "--:--"
                    : departure.scheduledDeparture().format(DEPARTURE_TIME_FORMAT);
            String delayText = departure.hasDelayInfo()
                    ? "+" + departure.effectiveDelayMinutes() + " min"
                    : "n/a";
            String statusText = departure.cancelled() ? "CANCELLED" : "OK";
            System.out.printf(
                    "%-7s %-10s %-28s %-10s %-10s %-10s%n",
                    timeText,
                    truncate(departure.lineName(), 10),
                    truncate(departure.destination(), 28),
                    truncate(departure.platform(), 10),
                    delayText,
                    statusText
            );
        }
    }

    public void printError(String prefix, String message) {
        System.out.println(prefix + ": " + message);
    }

    private String formatOffset(int offsetMinutes) {
        if (offsetMinutes == 0) {
            return "live";
        }
        return (offsetMinutes > 0 ? "+" : "") + offsetMinutes + " min";
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }
}
