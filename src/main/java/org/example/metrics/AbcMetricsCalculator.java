package org.example.metrics;

import org.example.model.AbcMetrics;
import org.example.model.ClassInfo;

import java.util.Map;

public class AbcMetricsCalculator {

    public AbcMetrics calculate(Map<String, ClassInfo> classes) {
        long a = 0;
        long b = 0;
        long c = 0;

        for (var info : classes.values()) {
            a += info.abc().a();
            b += info.abc().b();
            c += info.abc().c();
        }

        return new AbcMetrics(a, b, c);
    }

}
