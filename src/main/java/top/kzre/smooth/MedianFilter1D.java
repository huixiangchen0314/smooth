package top.kzre.smooth;

import java.util.Arrays;

public class MedianFilter1D implements Filter1D {

    private static final MedianFilter1D INSTANCE = new MedianFilter1D();

    private MedianFilter1D() {}

    public static MedianFilter1D instance() {
        return INSTANCE;
    }

    public static FilterState newState(int windowSize) {
        return new State(windowSize);
    }

    @Override
    public double filter(double value, FilterState state) {
        State s = (State) state;
        s.buffer[s.index] = value;
        s.index = (s.index + 1) % s.window;
        if (s.count < s.window) s.count++;

        double[] copy = Arrays.copyOf(s.buffer, s.count);
        Arrays.sort(copy);
        if (s.count % 2 == 1) {
            return copy[s.count / 2];
        } else {
            return (copy[s.count / 2 - 1] + copy[s.count / 2]) / 2.0;
        }
    }

    public static class State implements FilterState {
        final int window;
        final double[] buffer;
        int index;
        int count;

        State(int window) {
            this.window = window;
            this.buffer = new double[window];
            this.index = 0;
            this.count = 0;
        }
    }
}