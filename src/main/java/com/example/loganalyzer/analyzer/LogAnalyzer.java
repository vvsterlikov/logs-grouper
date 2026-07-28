package com.example.loganalyzer.analyzer;

import com.example.loganalyzer.aggregator.AggregationResult;
import com.example.loganalyzer.aggregator.LogAggregator;
import com.example.loganalyzer.exception.LogAnalysisException;
import com.example.loganalyzer.parser.EcsLogEntry;
import com.example.loganalyzer.parser.LogParser;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public class LogAnalyzer {

    private final LogParser logParser;
    private final LogAggregator logAggregator;
    private final PrintStream errorOut;

    public LogAnalyzer(LogParser logParser, LogAggregator logAggregator, PrintStream errorOut) {
        this.logParser = logParser;
        this.logAggregator = logAggregator;
        this.errorOut = errorOut;
    }

    public List<AggregationResult> analyze(Path filePath) {
        AtomicLong lineNumber = new AtomicLong(0);

        try (var lines = Files.lines(filePath, StandardCharsets.UTF_8)) {
            var entries = lines
                    .map(line -> parseLine(line, lineNumber.incrementAndGet()))
                    .filter(Optional::isPresent)
                    .map(Optional::get);

            return logAggregator.aggregate(entries);
        } catch (IOException e) {
            throw new LogAnalysisException("Ошибка чтения файла: " + filePath, e);
        }
    }

    private Optional<EcsLogEntry> parseLine(String line, long lineNumber) {
        try {
            Optional<EcsLogEntry> entry = logParser.parse(line);
            if (entry.isEmpty()) {
                errorOut.println("Предупреждение: Пропущена строка " + lineNumber + ": отсутствуют обязательные поля");
            }
            return entry;
        } catch (LogAnalysisException e) {
            errorOut.println("Предупреждение: Пропущена строка " + lineNumber + ": невалидный JSON");
            return Optional.empty();
        }
    }
}
