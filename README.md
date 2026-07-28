# logs-grouper

Консольное приложение на Java 21 для анализа ECS-логов в формате JSON-lines.
Реализовано согласно [spec.adoc](spec.adoc).

## Сборка

```bash
mvn package
```

Собранный fat JAR появится в `target/log-analyzer.jar`.

## Запуск

```bash
java -jar target/log-analyzer.jar <файл_с_логами>
```

Вывод — таблица `logger\tlevel\tcount`, отсортированная по `count` по убыванию.

## Тесты

```bash
mvn test
```
