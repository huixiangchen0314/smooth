package top.kzre.smooth;

public class SmaFilter2D implements Filter2D {

    private static final SmaFilter2D INSTANCE = new SmaFilter2D();

    private SmaFilter2D() {}

    public static SmaFilter2D instance() {
        return INSTANCE;
    }

    public static FilterState newState(int windowSize) {
        return new State(windowSize);
    }

    @Override
    public double filter(double x, double y, FilterState filterState) {
        State s = (State) filterState;
        s.xBuf[s.index] = x;
        s.yBuf[s.index] = y;
        s.index = (s.index + 1) % s.window;
        if (s.count < s.window) s.count++;

        double sumX = 0, sumY = 0;
        for (int i = 0; i < s.count; i++) {
            sumX += s.xBuf[i];
            sumY += s.yBuf[i];
        }
        double avgX = sumX / s.count;
        double avgY = sumY / s.count;
        s.filteredX = avgX;
        s.filteredY = avgY;
        double dx = avgX - s.lastX;
        double dy = avgY - s.lastY;
        s.lastX = avgX;
        s.lastY = avgY;
        return Math.hypot(dx, dy);
    }

    public static class State implements FilterState {
        final int window;
        final double[] xBuf, yBuf;
        int index;
        int count;
        double filteredX, filteredY;
        double lastX, lastY;

        State(int window) {
            this.window = window;
            this.xBuf = new double[window];
            this.yBuf = new double[window];
            this.index = 0;
            this.count = 0;
        }

        public double getFilteredX() { return filteredX; }
        public double getFilteredY() { return filteredY; }
    }
}