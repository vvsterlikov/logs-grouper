package com.example.loganalyzer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LauncherTest {

    @TempDir
    Path tempDir;

    private static PrintStream stream(ByteArrayOutputStream buffer) {
        return new PrintStream(buffer, true, StandardCharsets.UTF_8);
    }

    @Test
    void exitsWithErrorWhenNoArgumentProvided() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();

        int exitCode = Launcher.run(new String[0], stream(out), stream(err));

        assertEquals(1, exitCode);
        assertTrue(err.toString(StandardCharsets.UTF_8).contains("Не указан путь к файлу"));
    }

    @Test
    void exitsWithErrorWhenFileNotFound() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();

        int exitCode = Launcher.run(new String[] {"nonexistent.log"}, stream(out), stream(err));

        assertEquals(1, exitCode);
        assertTrue(err.toString(StandardCharsets.UTF_8).contains("Файл не найден: nonexistent.log"));
    }

    @Test
    void printsMessageAndSucceedsForEmptyFile() throws Exception {
        Path file = tempDir.resolve("empty.json");
        Files.writeString(file, "", StandardCharsets.UTF_8);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();

        int exitCode = Launcher.run(new String[] {file.toString()}, stream(out), stream(err));

        assertEquals(0, exitCode);
        assertTrue(out.toString(StandardCharsets.UTF_8).contains("Файл пуст или не содержит корректных записей"));
    }

    @Test
    void printsSortedTableForValidFile() throws Exception {
        Path file = tempDir.resolve("valid.json");
        Files.writeString(file, String.join("\n",
                "{\"logger_name\":\"com.example.Main\",\"level\":\"WARN\"}",
                "{\"logger_name\":\"com.example.Main\",\"level\":\"INFO\"}",
                "{\"logger_name\":\"com.example.Main\",\"level\":\"INFO\"}",
                "{\"logger_name\":\"com.example.Main\",\"level\":\"INFO\"}"
        ), StandardCharsets.UTF_8);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();

        int exitCode = Launcher.run(new String[] {file.toString()}, stream(out), stream(err));

        assertEquals(0, exitCode);
        String[] lines = out.toString(StandardCharsets.UTF_8).strip().split(System.lineSeparator());
        assertEquals("com.example.Main\tINFO\t3", lines[0]);
        assertEquals("com.example.Main\tWARN\t1", lines[1]);
    }
}
