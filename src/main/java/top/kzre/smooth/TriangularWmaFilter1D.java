package top.kzre.smooth;

public class TriangularWmaFilter1D implements Filter1D {

    private static final TriangularWmaFilter1D INSTANCE = new TriangularWmaFilter1D();

    private TriangularWmaFilter1D() {}

    public static TriangularWmaFilter1D instance() {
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

        double weightedSum = 0.0;
        double weightSum = 0.0;
        for (int i = 0; i < s.count; i++) {
            int idx = (s.index - 1 - i + s.window) % s.window;  // 最近的在最后
            double w = i + 1; // 线性递增权重
            weightedSum += w * s.buffer[idx];
            weightSum += w;
        }
        return weightedSum / weightSum;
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