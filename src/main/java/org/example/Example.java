package org.example;

import org.example.model.AnalysisReport;
import org.example.model.ClassInfo;
import org.example.reader.JarClassReader;
import org.example.report.JsonReportWriter;
import org.example.report.ReportBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class Example {

    public static void main(String[] args) {
        int exitCode = run(args);

        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    private static int run(String[] args) {
        if (args.length != 2) {
            System.err.println("Нужно указать путь к JAR и путь к JSON-отчёту.");
            System.out.println("Аргументы: <input.jar> <output.json>");
            System.out.println("Пример: src/main/resources/sample.jar reports/sample.json");
            return 2;
        }

        try {
            Path input = Path.of(args[0]);
            Path output = Path.of(args[1]);

            if (!Files.isRegularFile(input)) {
                System.err.println("Входной файл не найден или не является файлом: " + input);
                return 1;
            }

            if (Files.exists(output) && Files.isSameFile(input, output)) {
                System.err.println("Путь отчёта не должен совпадать с входным JAR.");
                return 2;
            }

            JarClassReader reader = new JarClassReader();
            Map<String, ClassInfo> types = reader.read(input);

            ReportBuilder builder = new ReportBuilder();
            AnalysisReport report = builder.build(input.toString(), types);

            JsonReportWriter writer = new JsonReportWriter();
            writer.write(report, output);

            System.out.println(report);
            System.out.println("Отчёт сохранён: " + output.toAbsolutePath());

            return 0;
        } catch (IOException exception) {
            System.err.println("Ошибка чтения JAR или записи отчёта: " + exception.getMessage());
            return 1;
        } catch (IllegalArgumentException exception) {
            System.err.println("Некорректный путь или данные для анализа: " + exception.getMessage());
            return 1;
        } catch (SecurityException exception) {
            System.err.println("Нет разрешения на доступ к файлу: " + exception.getMessage());
            return 1;
        }
    }

}
