package org.example.reader;

import org.example.metrics.StructureMetricsCalculator;
import org.example.model.ClassInfo;
import org.example.model.StructureMetrics;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JarClassReaderTest {

    private static final String ENTRY_NAME = "example/Broken.class";
    private static final String FIXTURE_PREFIX = "org/example/reader/fixtures/ClassKindFixtures$";

    @TempDir
    Path directory;

    @ParameterizedTest
    @MethodSource("argumentsForReadWithInvalidClass")
    void readWithInvalidClass(byte[] bytecode) throws IOException {
        Path jarPath = directory.resolve("invalid-class.jar");

        try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(jarPath))) {
            jar.putNextEntry(new JarEntry(ENTRY_NAME));
            jar.write(bytecode);
            jar.closeEntry();
        }

        JarClassReader reader = new JarClassReader();

        IOException exception = assertThrows(IOException.class, () -> reader.read(jarPath));
        assertTrue(exception.getMessage().contains(ENTRY_NAME));
        assertTrue(exception.getMessage().contains(jarPath.toString()));
        assertNotNull(exception.getCause());
    }

    @Test
    void readWithDifferentClassKindsAndFields() throws IOException {
        Map<String, byte[]> entries = new LinkedHashMap<>();
        for (String name : new String[]{"AbstractType", "Mode", "Pair", "Fields", "Fields$Member"}) {
            entries.put(FIXTURE_PREFIX + name + ".class", fixtureBytes(name));
        }

        JarClassReader reader = new JarClassReader();
        Map<String, ClassInfo> classes = reader.read(writeJar(entries));

        assertEquals(5, classes.size());
        assertEquals(1, classes.get(FIXTURE_PREFIX + "AbstractType").fieldCount());
        assertEquals(3, classes.get(FIXTURE_PREFIX + "Mode").fieldCount());
        assertEquals(2, classes.get(FIXTURE_PREFIX + "Pair").fieldCount());
        assertEquals(2, classes.get(FIXTURE_PREFIX + "Fields").fieldCount());
        assertEquals(1, classes.get(FIXTURE_PREFIX + "Fields$Member").fieldCount());

        StructureMetricsCalculator calculator = new StructureMetricsCalculator();
        StructureMetrics metrics = calculator.calculate(classes);

        assertEquals(5, metrics.classCount());
        assertEquals(0, metrics.maxDepth());
        assertEquals(1.8, metrics.averageFields(), 0.000001);
    }

    @Test
    void readWithIgnoredEntries() throws IOException {
        Map<String, byte[]> entries = new LinkedHashMap<>();
        entries.put(FIXTURE_PREFIX + "Fields.class", fixtureBytes("Fields"));
        entries.put("module-info.class", new byte[0]);
        entries.put("example/package-info.class", new byte[0]);
        entries.put("META-INF/versions/21/example/Versioned.class", new byte[0]);
        entries.put("notes.txt", new byte[0]);

        JarClassReader reader = new JarClassReader();
        Map<String, ClassInfo> classes = reader.read(writeJar(entries));

        assertEquals(1, classes.size());
        assertTrue(classes.containsKey(FIXTURE_PREFIX + "Fields"));
    }

    @Test
    void readWithEmptyJar() throws IOException {
        JarClassReader reader = new JarClassReader();

        assertTrue(reader.read(writeJar(Map.of())).isEmpty());
    }

    @Test
    void readWithoutExecutingStaticInitializer() throws IOException {
        JarClassReader reader = new JarClassReader();
        Map<String, ClassInfo> classes = reader.read(writeJar(Map.of(
                FIXTURE_PREFIX + "NeverInitialized.class", fixtureBytes("NeverInitialized")
        )));
        ClassInfo info = classes.get(FIXTURE_PREFIX + "NeverInitialized");

        assertEquals(1, info.fieldCount());
        assertTrue(info.methods().stream().anyMatch(method -> method.name().equals("<clinit>")));
    }

    private Path writeJar(Map<String, byte[]> entries) throws IOException {
        Path jarPath = directory.resolve("fixtures.jar");
        try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(jarPath))) {
            for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
                jar.putNextEntry(new JarEntry(entry.getKey()));
                jar.write(entry.getValue());
                jar.closeEntry();
            }
        }
        return jarPath;
    }

    private byte[] fixtureBytes(String name) throws IOException {
        String resource = "/" + FIXTURE_PREFIX + name + ".class";
        try (InputStream input = Objects.requireNonNull(getClass().getResourceAsStream(resource), resource)) {
            return input.readAllBytes();
        }
    }

    private static Stream<byte[]> argumentsForReadWithInvalidClass() {
        ClassWriter writer = new ClassWriter(0);
        writer.visit(Opcodes.V17, Opcodes.ACC_PUBLIC, "example/Broken",
                null, "java/lang/Object", null);
        writer.visitEnd();
        byte[] validClass = writer.toByteArray();

        byte[] wrongMagic = validClass.clone();
        wrongMagic[0] = 0;

        byte[] unsupportedVersion = validClass.clone();
        unsupportedVersion[6] = 127;
        unsupportedVersion[7] = (byte) 0xFF;

        return Stream.of(
                new byte[0],
                wrongMagic,
                Arrays.copyOf(validClass, 10),
                unsupportedVersion
        );
    }

}
