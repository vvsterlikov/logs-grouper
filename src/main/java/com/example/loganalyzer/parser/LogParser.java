package com.example.loganalyzer.parser;

import com.example.loganalyzer.exception.LogAnalysisException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Optional;

public class LogParser {

    private static final String LOGGER_FIELD = "logger_name";
    private static final String LEVEL_FIELD = "level";

    private final ObjectMapper objectMapper;

    public LogParser() {
        this(new ObjectMapper());
    }

    public LogParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Парсит одну строку JSON-lines в ECS-запись.
     *
     * @throws LogAnalysisException если строка не является валидным JSON
     * @return Optional.empty(), если обязательные поля log.logger/log.level отсутствуют
     */
    public Optional<EcsLogEntry> parse(String line) {
        JsonNode root;
        try {
            root = objectMapper.readTree(line);
        } catch (JsonProcessingException e) {
            throw new LogAnalysisException("невалидный JSON", e);
        }

        if (root == null || !root.isObject()) {
            throw new LogAnalysisException("невалидный JSON");
        }

        String logger = textOf(root, LOGGER_FIELD);
        String level = textOf(root, LEVEL_FIELD);

        if (logger == null || logger.isEmpty() || level == null || level.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(new EcsLogEntry(logger, level));
    }

    private static String textOf(JsonNode root, String fieldName) {
        JsonNode node = root.get(fieldName);
        return (node == null || node.isNull()) ? null : node.asText();
    }
}
