package org.example.metrics;

import org.example.model.ClassInfo;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class InheritanceDepthCalculator {

    private final Map<String, ClassInfo> classes;
    private final Map<String, Integer> cache = new HashMap<>();

    public InheritanceDepthCalculator(Map<String, ClassInfo> classes) {
        this.classes = Map.copyOf(classes);
    }

    public int depth(String className) {
        return calculate(className, new HashSet<>());
    }

    private int calculate(String className, Set<String> visiting) {
        Integer cached = cache.get(className);
        if (cached != null) {
            return cached;
        }

        ClassInfo info = classes.get(className);
        if (info == null) {
            throw new IllegalArgumentException("Неизвестный тип: " + className);
        }
        if (!visiting.add(className)) {
            throw new IllegalArgumentException("Цикл наследования: " + className);
        }

        int result = 0;
        String parentName = info.superName();

        if (parentName != null && classes.containsKey(parentName)) {
            result = 1 + calculate(parentName, visiting);
        }

        visiting.remove(className);
        cache.put(className, result);
        return result;
    }

}
