package org.example.model;

public record MethodCall(
        String owner,
        String name,
        String descriptor
) {
}
