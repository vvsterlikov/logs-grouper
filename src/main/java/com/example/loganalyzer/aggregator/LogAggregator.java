package com.example.loganalyzer.aggregator;

import com.example.loganalyzer.parser.EcsLogEntry;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class LogAggregator {

    public List<AggregationResult> aggregate(Stream<EcsLogEntry> entries) {
        Map<EcsLogEntry, Long> counts = entries.collect(
                Collectors.groupingBy(Function.identity(), Collectors.counting()));

        return counts.entrySet().stream()
                .map(e -> new AggregationResult(e.getKey().logger(), e.getKey().level(), e.getValue()))
                .sorted(Comparator.naturalOrder())
                .collect(Collectors.toList());
    }
}
