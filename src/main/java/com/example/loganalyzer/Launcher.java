package com.example.loganalyzer;

import com.example.loganalyzer.aggregator.AggregationResult;
import com.example.loganalyzer.aggregator.LogAggregator;
import com.example.loganalyzer.analyzer.LogAnalyzer;
import com.example.loganalyzer.exception.LogAnalysisException;
import com.example.loganalyzer.parser.LogParser;
import com.example.loganalyzer.writer.ResultWriter;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Launcher {

    private static final int EXIT_SUCCESS = 0;
    private static final int EXIT_FAILURE = 1;

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(System.err, true, StandardCharsets.UTF_8);
        System.exit(run(args, out, err));
    }

    static int run(String[] args, PrintStream out, PrintStream err) {
        if (args.length == 0 || args[0].isBlank()) {
            err.println("Ошибка: Не указан путь к файлу.");
            err.println("Использование: java -jar log-analyzer.jar <файл_с_логами>");
            return EXIT_FAILURE;
        }

        Path filePath = Path.of(args[0]);

        if (!Files.exists(filePath)) {
            err.println("Ошибка: Файл не найден: " + args[0]);
            return EXIT_FAILURE;
        }

        if (!Files.isRegularFile(filePath)) {
            err.println("Ошибка: Указанный путь не является файлом: " + args[0]);
            return EXIT_FAILURE;
        }

        try {
            LogAnalyzer analyzer = new LogAnalyzer(new LogParser(), new LogAggregator(), err);
            List<AggregationResult> results = analyzer.analyze(filePath);

            if (results.isEmpty()) {
                out.println("Файл пуст или не содержит корректных записей");
                return EXIT_SUCCESS;
            }

            new ResultWriter(out).write(results);
            return EXIT_SUCCESS;
        } catch (LogAnalysisException e) {
            err.println("Ошибка: " + e.getMessage());
            return EXIT_FAILURE;
        } catch (Exception e) {
            err.println("Ошибка: Непредвиденная ошибка: " + e.getMessage());
            return EXIT_FAILURE;
        }
    }
}
