package com.example.loganalyzer.writer;

import com.example.loganalyzer.aggregator.AggregationResult;

import java.io.PrintStream;
import java.util.List;

public class ResultWriter {

    private static final String COLUMN_SEPARATOR = "\t";

    private final PrintStream out;

    public ResultWriter(PrintStream out) {
        this.out = out;
    }

    public void write(List<AggregationResult> results) {
        for (AggregationResult result : results) {
            out.println(result.logger() + COLUMN_SEPARATOR + result.level() + COLUMN_SEPARATOR + result.count());
        }
    }
}
