package top.kzre.smooth;

public class SmaFilter1D implements Filter1D {

    public static FilterState newState(int windowSize) {
        return new State(windowSize);
    }

    @Override
    public double filter(double value, FilterState state) {
        State s = (State) state;
        // 循环缓冲区
        s.buffer[s.index] = value;
        s.index = (s.index + 1) % s.window;
        if (s.count < s.window) s.count++;

        double sum = 0.0;
        for (int i = 0; i < s.count; i++) {
            sum += s.buffer[i];
        }
        return sum / s.count;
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