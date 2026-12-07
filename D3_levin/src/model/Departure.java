package model;

import java.time.OffsetDateTime;

public record Departure(
        String lineName,
        String category,
        String destination,
        String platform,
        OffsetDateTime scheduledDeparture,
        Integer delayMinutes,
        boolean cancelled
) {
    public int effectiveDelayMinutes() {
        return delayMinutes == null ? 0 : delayMinutes;
    }

    public boolean hasDelayInfo() {
        return delayMinutes != null;
    }
}
