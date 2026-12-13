package org.example.report;

import org.example.model.AbcMetrics;
import org.example.model.AnalysisReport;
import org.example.model.ClassInfo;
import org.example.model.ClassMetrics;
import org.example.model.StructureMetrics;
import org.example.report.fixtures.ReportFixtures;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportBuilderTest {

    private final ReportBuilder builder = new ReportBuilder();

    @Test
    void buildWithClassesAndInterface() {
        AnalysisReport report = builder.build(ReportFixtures.INPUT_FILE, ReportFixtures.types());

        assertEquals(ReportFixtures.INPUT_FILE, report.inputFile());
        assertEquals(new StructureMetrics(2, 1, 0.5, 1.5), report.structure());
        assertEquals(0.5, report.averageOverriddenMethods(), 0.000001);
        assertEquals(new AbcMetrics(3, 4, 12), report.abc());
        assertEquals(13.0, report.abc().value(), 0.000001);
        assertEquals(List.of("A", "B"), report.classes().stream().map(ClassMetrics::name).toList());
        assertEquals(0, report.classes().get(0).overriddenMethodCount());
        assertEquals(1, report.classes().get(1).overriddenMethodCount());
        assertEquals(1, report.interfaces().size());
        assertEquals(ReportFixtures.CONTRACT_NAME, report.interfaces().get(0).name());
    }

    @Test
    void buildWithEmptyInput() {
        AnalysisReport report = builder.build(ReportFixtures.INPUT_FILE, Map.of());

        assertEquals(new StructureMetrics(0, 0, 0.0, 0.0), report.structure());
        assertEquals(0.0, report.averageOverriddenMethods(), 0.000001);
        assertEquals(new AbcMetrics(0, 0, 0), report.abc());
        assertTrue(report.classes().isEmpty());
        assertTrue(report.interfaces().isEmpty());
    }

    @Test
    void buildWithInterfaceOnly() {
        ClassInfo contract = ReportFixtures.types().get(ReportFixtures.CONTRACT_NAME);
        AnalysisReport report = builder.build(ReportFixtures.INPUT_FILE, Map.of(contract.name(), contract));

        assertEquals(new StructureMetrics(0, 0, 0.0, 0.0), report.structure());
        assertEquals(0.0, report.averageOverriddenMethods(), 0.000001);
        assertEquals(new AbcMetrics(0, 0, 12), report.abc());
        assertTrue(report.classes().isEmpty());
        assertEquals(1, report.interfaces().size());
    }

}
