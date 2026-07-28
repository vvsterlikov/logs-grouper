package com.example.loganalyzer.aggregator;

public record AggregationResult(String logger, String level, long count)
        implements Comparable<AggregationResult> {

    @Override
    public int compareTo(AggregationResult other) {
        return Long.compare(other.count, this.count);
    }
}
