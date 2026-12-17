package org.example.metrics;

import org.example.model.ClassInfo;
import org.example.reader.JarClassReader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MethodsCalculatorBytecodeTest {

    private static final String FIXTURE_PREFIX = "org/example/metrics/fixtures/GenericMethodFixtures$";

    @TempDir
    Path directory;

    @Test
    void countWithGenericInterfacesAndOverload() throws IOException {
        Map<String, ClassInfo> classes = readFixtures("Sink", "OtherSink", "TextSink");
        ClassInfo child = classes.get(FIXTURE_PREFIX + "TextSink");
        MethodsCalculator calculator = new MethodsCalculator(classes);

        assertEquals(1, calculator.count(child));
        assertEquals(2L, child.abc().b());
    }

    @Test
    void countWithGenericSuperclass() throws IOException {
        Map<String, ClassInfo> classes = readFixtures("GenericParent", "TextChild");
        ClassInfo child = classes.get(FIXTURE_PREFIX + "TextChild");
        MethodsCalculator calculator = new MethodsCalculator(classes);

        assertEquals(1, calculator.count(child));
    }

    @Test
    void countWithoutInterfaceInJar() throws IOException {
        Map<String, ClassInfo> classes = readFixtures("TextSink");
        ClassInfo child = classes.get(FIXTURE_PREFIX + "TextSink");
        MethodsCalculator calculator = new MethodsCalculator(classes);

        assertEquals(0, calculator.count(child));
    }

    @ParameterizedTest
    @CsvSource({
            "TextSource, StringSource",
            "NumberSource, IntegerSource"
    })
    void countWithExternalCovariantReturn(
            String parentName,
            String childName
    ) throws IOException {
        Map<String, ClassInfo> classes = readFixtures(parentName, childName);
        ClassInfo child = classes.get(FIXTURE_PREFIX + childName);
        MethodsCalculator calculator = new MethodsCalculator(classes);

        assertEquals(1, calculator.count(child));
    }

    @Test
    void countWithTransitiveInterfaceDiamond() throws IOException {
        Map<String, ClassInfo> classes = readFixtures(
                "RootTask", "LeftTask", "RightTask", "TaskParent", "TaskLeaf"
        );
        ClassInfo child = classes.get(FIXTURE_PREFIX + "TaskLeaf");
        MethodsCalculator calculator = new MethodsCalculator(classes);

        assertEquals(1, calculator.count(child));
    }

    private Map<String, ClassInfo> readFixtures(String... names) throws IOException {
        Path jarPath = directory.resolve("fixtures.jar");

        try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(jarPath))) {
            for (String name : names) {
                String entryName = FIXTURE_PREFIX + name + ".class";
                jar.putNextEntry(new JarEntry(entryName));

                try (InputStream input = Objects.requireNonNull(
                        getClass().getResourceAsStream("/" + entryName), entryName
                )) {
                    input.transferTo(jar);
                }

                jar.closeEntry();
            }
        }

        JarClassReader reader = new JarClassReader();
        return reader.read(jarPath);
    }

}
