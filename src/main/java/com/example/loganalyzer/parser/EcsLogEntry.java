package com.example.loganalyzer.parser;

public record EcsLogEntry(String logger, String level) {

    public EcsLogEntry {
        if (logger == null || logger.isEmpty()) {
            throw new IllegalArgumentException("logger must not be empty");
        }
        if (level == null || level.isEmpty()) {
            throw new IllegalArgumentException("level must not be empty");
        }
    }
}
