package logic;

import model.DelayReport;
import model.Departure;

import java.util.List;

public class DelayFilterService {
    public DelayReport analyze(List<Departure> departures, int maxDelayMinutes) {
        List<Departure> matching = departures.stream()
                .filter(departure -> departure.effectiveDelayMinutes() <= maxDelayMinutes)
                .toList();

        int totalFetched = departures.size();
        int delayedCount = 0;
        int cancelledCount = 0;
        int totalDelay = 0;
        int maxDelay = 0;

        for (Departure departure : departures) {
            int delay = departure.effectiveDelayMinutes();
            if (delay > 0) {
                delayedCount++;
            }
            if (departure.cancelled()) {
                cancelledCount++;
            }
            totalDelay += delay;
            if (delay > maxDelay) {
                maxDelay = delay;
            }
        }

        double averageDelay = totalFetched == 0 ? 0.0 : (double) totalDelay / totalFetched;

        return new DelayReport(
                totalFetched,
                matching.size(),
                delayedCount,
                cancelledCount,
                averageDelay,
                maxDelay,
                matching
        );
    }
}
