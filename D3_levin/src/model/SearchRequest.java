package model;

public record SearchRequest(
        String station,
        int limit,
        int maxDelayMinutes,
        int timeOffsetMinutes
) {
}
