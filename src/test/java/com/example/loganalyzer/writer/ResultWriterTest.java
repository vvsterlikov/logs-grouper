package com.example.loganalyzer.writer;

import com.example.loganalyzer.aggregator.AggregationResult;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResultWriterTest {

    @Test
    void writesTabSeparatedColumnsWithoutHeader() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        ResultWriter writer = new ResultWriter(new PrintStream(buffer, true, StandardCharsets.UTF_8));

        writer.write(List.of(
                new AggregationResult("com.example.Application", "INFO", 1523),
                new AggregationResult("com.example.Application", "ERROR", 89)
        ));

        String expected = "com.example.Application\tINFO\t1523" + System.lineSeparator()
                + "com.example.Application\tERROR\t89" + System.lineSeparator();
        assertEquals(expected, buffer.toString(StandardCharsets.UTF_8));
    }

    @Test
    void writesNothingForEmptyResults() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        ResultWriter writer = new ResultWriter(new PrintStream(buffer, true, StandardCharsets.UTF_8));

        writer.write(List.of());

        assertEquals("", buffer.toString(StandardCharsets.UTF_8));
    }
}
