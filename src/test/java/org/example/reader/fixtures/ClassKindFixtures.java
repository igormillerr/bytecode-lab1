package org.example.reader.fixtures;

public class ClassKindFixtures {

    public static abstract class AbstractType {
        private int value;
    }

    public enum Mode {
        FIRST, SECOND
    }

    public record Pair(int left, int right) {
    }

    public static class Fields {
        private static int shared;
        private int own;

        public class Member {
            public int value() {
                return own;
            }
        }
    }

    public static class NeverInitialized {
        public static final int VALUE = fail();

        private static int fail() {
            throw new AssertionError("The analyzer must not initialize this class");
        }
    }
}
