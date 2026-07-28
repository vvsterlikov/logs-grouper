package com.example.loganalyzer.aggregator;

import com.example.loganalyzer.parser.EcsLogEntry;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class LogAggregatorTest {

    private final LogAggregator aggregator = new LogAggregator();

    @Test
    void groupsByLoggerAndLevelWithCounts() {
        Stream<EcsLogEntry> entries = Stream.of(
                new EcsLogEntry("com.example.A", "INFO"),
                new EcsLogEntry("com.example.A", "INFO"),
                new EcsLogEntry("com.example.A", "ERROR"),
                new EcsLogEntry("com.example.B", "INFO")
        );

        List<AggregationResult> results = aggregator.aggregate(entries);

        assertEquals(3, results.size());
        assertTrue(results.contains(new AggregationResult("com.example.A", "INFO", 2)));
        assertTrue(results.contains(new AggregationResult("com.example.A", "ERROR", 1)));
        assertTrue(results.contains(new AggregationResult("com.example.B", "INFO", 1)));
    }

    @Test
    void sortsResultsByCountDescending() {
        Stream<EcsLogEntry> entries = Stream.of(
                new EcsLogEntry("Logger1", "INFO"),
                new EcsLogEntry("Logger2", "INFO"),
                new EcsLogEntry("Logger2", "INFO"),
                new EcsLogEntry("Logger3", "INFO"),
                new EcsLogEntry("Logger3", "INFO"),
                new EcsLogEntry("Logger3", "INFO")
        );

        List<AggregationResult> results = aggregator.aggregate(entries);

        assertEquals(3, results.size());
        assertEquals(3, results.get(0).count());
        assertEquals(2, results.get(1).count());
        assertEquals(1, results.get(2).count());
    }

    @Test
    void returnsEmptyListForEmptyStream() {
        List<AggregationResult> results = aggregator.aggregate(Stream.empty());

        assertTrue(results.isEmpty());
    }
}
