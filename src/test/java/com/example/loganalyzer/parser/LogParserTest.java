package com.example.loganalyzer.parser;

import com.example.loganalyzer.exception.LogAnalysisException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class LogParserTest {

    private final LogParser parser = new LogParser();

    @Test
    void parsesValidEcsLine() {
        String line = "{\"@timestamp\":\"2026-07-28T10:15:30.123Z\",\"logger_name\":\"com.example.Application\",\"level\":\"INFO\",\"message\":\"Application started\"}";

        Optional<EcsLogEntry> result = parser.parse(line);

        assertTrue(result.isPresent());
        assertEquals("com.example.Application", result.get().logger());
        assertEquals("INFO", result.get().level());
    }

    @Test
    void returnsEmptyWhenLoggerFieldMissing() {
        String line = "{\"level\":\"INFO\"}";

        Optional<EcsLogEntry> result = parser.parse(line);

        assertTrue(result.isEmpty());
    }

    @Test
    void returnsEmptyWhenLevelFieldMissing() {
        String line = "{\"logger_name\":\"com.example.Application\"}";

        Optional<EcsLogEntry> result = parser.parse(line);

        assertTrue(result.isEmpty());
    }

    @Test
    void returnsEmptyWhenBothFieldsMissing() {
        String line = "{\"message\":\"no relevant fields\"}";

        Optional<EcsLogEntry> result = parser.parse(line);

        assertTrue(result.isEmpty());
    }

    @Test
    void throwsOnInvalidJson() {
        String line = "not a json line";

        assertThrows(LogAnalysisException.class, () -> parser.parse(line));
    }

    @Test
    void throwsOnNonObjectJson() {
        String line = "[1, 2, 3]";

        assertThrows(LogAnalysisException.class, () -> parser.parse(line));
    }

    @Test
    void supportsAnyCharactersInLoggerAndLevel() {
        String line = "{\"logger_name\":\"com.example.Application With Space\",\"level\":\"CUSTOM LEVEL\"}";

        Optional<EcsLogEntry> result = parser.parse(line);

        assertTrue(result.isPresent());
        assertEquals("com.example.Application With Space", result.get().logger());
        assertEquals("CUSTOM LEVEL", result.get().level());
    }
}
