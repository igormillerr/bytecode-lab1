package org.example.reader;

import org.example.model.ClassInfo;
import org.example.visitor.ClassInfoCollector;
import org.objectweb.asm.ClassReader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class JarClassReader {

    public Map<String, ClassInfo> read(Path path) throws IOException {
        Map<String, ClassInfo> classes = new HashMap<>();

        try (JarFile jar = new JarFile(path.toFile())) {
            Enumeration<JarEntry> entries = jar.entries();

            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String entryName = entry.getName();

                if (entry.isDirectory()
                        || !entryName.endsWith(".class")
                        || entryName.startsWith("META-INF/versions/")) {
                    continue;
                }

                String simpleName = entryName.substring(entryName.lastIndexOf('/') + 1);
                if (simpleName.equals("module-info.class") || simpleName.equals("package-info.class")) {
                    continue;
                }

                ClassInfoCollector collector = new ClassInfoCollector();
                try (InputStream input = jar.getInputStream(entry)) {
                    byte[] bytecode = input.readAllBytes();
                    if (!hasClassHeader(bytecode)) {
                        throw new IOException("Неверный или неполный заголовок .class");
                    }

                    ClassReader reader = new ClassReader(bytecode);
                    reader.accept(collector, 0);
                } catch (IOException | IllegalArgumentException
                         | IndexOutOfBoundsException | NegativeArraySizeException exception) {
                    throw new IOException(
                            "Не удалось прочитать класс '" + entryName
                                    + "' из JAR '" + path + "': " + exception.getMessage(),
                            exception
                    );
                }

                ClassInfo info = collector.getClassInfo();
                classes.put(info.name(), info);
            }
        }
        return Map.copyOf(classes);
    }

    private boolean hasClassHeader(byte[] bytecode) {
        return bytecode.length >= 10
                && bytecode[0] == (byte) 0xCA
                && bytecode[1] == (byte) 0xFE
                && bytecode[2] == (byte) 0xBA
                && bytecode[3] == (byte) 0xBE;
    }

}
