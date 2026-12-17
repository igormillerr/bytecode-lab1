package org.example.report;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.model.AnalysisReport;
import org.example.report.fixtures.ReportFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JsonReportWriterTest {

    @TempDir
    Path directory;

    private final JsonReportWriter writer = new JsonReportWriter();

    @Test
    void writeWhenOutputIsDirectory() {
        ReportBuilder builder = new ReportBuilder();
        AnalysisReport report = builder.build(ReportFixtures.INPUT_FILE, ReportFixtures.types());

        assertThrows(IOException.class, () -> writer.write(report, directory));
    }

    @Test
    void writeWithCompleteReport() throws IOException {
        ReportBuilder builder = new ReportBuilder();
        AnalysisReport report = builder.build(ReportFixtures.INPUT_FILE, ReportFixtures.types());
        Path output = directory.resolve("nested/report.json");

        writer.write(report, output);

        ObjectMapper mapper = new ObjectMapper();
        JsonNode actual = mapper.readTree(Files.readString(output));

        try (InputStream input = Objects.requireNonNull(
                getClass().getResourceAsStream("/reports/expected.json")
        )) {
            JsonNode expected = mapper.readTree(input);
            assertEquals(expected, actual);
        }
    }

}
