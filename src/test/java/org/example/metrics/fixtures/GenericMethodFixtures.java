package org.example.metrics.fixtures;

public class GenericMethodFixtures {

    public interface Sink<T> {
        void accept(T value);
    }

    public interface OtherSink<T> {
        void accept(T value);
    }

    public static class TextSink implements Sink<String>, OtherSink<String> {
        @Override
        public void accept(String value) {
        }

        public void accept(Integer value) {
        }
    }

    public static class GenericParent<T> {
        public void accept(T value) {
        }
    }

    public static class TextChild extends GenericParent<String> {
        @Override
        public void accept(String value) {
        }
    }

    public interface TextSource {
        CharSequence get();
    }

    public static class StringSource implements TextSource {
        @Override
        public String get() {
            return "text";
        }
    }

    public static class NumberSource {
        public Number get() {
            return 0;
        }
    }

    public static class IntegerSource extends NumberSource {
        @Override
        public Integer get() {
            return 1;
        }
    }

    public interface RootTask {
        void run();
    }

    public interface LeftTask extends RootTask {
    }

    public interface RightTask extends RootTask {
    }

    public static abstract class TaskParent implements LeftTask {
    }

    public static class TaskLeaf extends TaskParent implements RightTask {
        @Override
        public void run() {
        }
    }
}
