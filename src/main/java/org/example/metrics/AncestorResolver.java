package org.example.metrics;

import org.example.model.ClassInfo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class AncestorResolver {

    private final Map<String, ClassInfo> classes;

    public AncestorResolver(Map<String, ClassInfo> classes) {
        this.classes = Map.copyOf(classes);
    }

    public List<ClassInfo> resolve(String className) {
        var start = classes.get(className);
        if (start == null) {
            throw new IllegalArgumentException("Неизвестный тип: " + className);
        }

        var result = new ArrayList<ClassInfo>();
        var visited = new HashSet<String>();
        var queue = new ArrayDeque<String>();

        visited.add(className);
        addParents(start, queue);

        while (!queue.isEmpty()) {
            String name = queue.removeFirst();
            if (!visited.add(name)) {
                continue;
            }

            var ancestor = classes.get(name);
            if (ancestor == null) {
                continue;
            }

            result.add(ancestor);
            addParents(ancestor, queue);
        }

        return List.copyOf(result);
    }

    public boolean contains(String className) {
        return classes.containsKey(className);
    }

    private void addParents(ClassInfo info, ArrayDeque<String> queue) {
        if (info.superName() != null) {
            queue.addLast(info.superName());
        }

        queue.addAll(info.interfaces());
    }

}
