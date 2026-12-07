package model;

import java.util.List;

public record DelayReport(
        int totalFetched,
        int matchingCount,
        int delayedCount,
        int cancelledCount,
        double averageDelayMinutes,
        int maxDelayMinutes,
        List<Departure> matchingDepartures
) {
}
