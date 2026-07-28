package com.example.loganalyzer.analyzer;

import com.example.loganalyzer.aggregator.AggregationResult;
import com.example.loganalyzer.aggregator.LogAggregator;
import com.example.loganalyzer.exception.LogAnalysisException;
import com.example.loganalyzer.parser.LogParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LogAnalyzerTest {

    @TempDir
    Path tempDir;

    private LogAnalyzer newAnalyzer(PrintStream errorOut) {
        return new LogAnalyzer(new LogParser(), new LogAggregator(), errorOut);
    }

    @Test
    void aggregatesValidEntriesFromFile() throws Exception {
        Path file = tempDir.resolve("valid.json");
        Files.writeString(file, String.join("\n",
                "{\"logger_name\":\"com.example.Application\",\"level\":\"INFO\"}",
                "{\"logger_name\":\"com.example.Application\",\"level\":\"INFO\"}",
                "{\"logger_name\":\"com.example.Application\",\"level\":\"ERROR\"}"
        ), StandardCharsets.UTF_8);

        LogAnalyzer analyzer = newAnalyzer(new PrintStream(new ByteArrayOutputStream()));
        List<AggregationResult> results = analyzer.analyze(file);

        assertEquals(2, results.size());
        assertEquals(new AggregationResult("com.example.Application", "INFO", 2), results.get(0));
    }

    @Test
    void skipsInvalidJsonLinesAndReportsWarning() throws Exception {
        Path file = tempDir.resolve("corrupted.json");
        Files.writeString(file, String.join("\n",
                "{\"logger_name\":\"com.example.Main\",\"level\":\"INFO\"}",
                "not a valid json",
                "{\"logger_name\":\"com.example.Main\",\"level\":\"INFO\"}"
        ), StandardCharsets.UTF_8);

        ByteArrayOutputStream errorBuffer = new ByteArrayOutputStream();
        LogAnalyzer analyzer = newAnalyzer(new PrintStream(errorBuffer, true, StandardCharsets.UTF_8));

        List<AggregationResult> results = analyzer.analyze(file);

        assertEquals(1, results.size());
        assertEquals(2, results.get(0).count());
        String warnings = errorBuffer.toString(StandardCharsets.UTF_8);
        assertTrue(warnings.contains("строка 2"));
        assertTrue(warnings.contains("невалидный JSON"));
    }

    @Test
    void skipsLinesMissingRequiredFieldsAndReportsWarning() throws Exception {
        Path file = tempDir.resolve("missing-fields.json");
        Files.writeString(file, String.join("\n",
                "{\"logger_name\":\"com.example.Main\",\"level\":\"INFO\"}",
                "{\"message\":\"no logger or level\"}"
        ), StandardCharsets.UTF_8);

        ByteArrayOutputStream errorBuffer = new ByteArrayOutputStream();
        LogAnalyzer analyzer = newAnalyzer(new PrintStream(errorBuffer, true, StandardCharsets.UTF_8));

        List<AggregationResult> results = analyzer.analyze(file);

        assertEquals(1, results.size());
        String warnings = errorBuffer.toString(StandardCharsets.UTF_8);
        assertTrue(warnings.contains("строка 2"));
        assertTrue(warnings.contains("отсутствуют обязательные поля"));
    }

    @Test
    void returnsEmptyListForEmptyFile() throws Exception {
        Path file = tempDir.resolve("empty.json");
        Files.writeString(file, "", StandardCharsets.UTF_8);

        LogAnalyzer analyzer = newAnalyzer(new PrintStream(new ByteArrayOutputStream()));
        List<AggregationResult> results = analyzer.analyze(file);

        assertTrue(results.isEmpty());
    }

    @Test
    void throwsLogAnalysisExceptionWhenFileCannotBeRead() {
        Path missing = tempDir.resolve("does-not-exist.json");
        LogAnalyzer analyzer = newAnalyzer(new PrintStream(new ByteArrayOutputStream()));

        assertThrows(LogAnalysisException.class, () -> analyzer.analyze(missing));
    }
}
