package top.kzre.smooth;

import java.util.Arrays;

public class MedianFilter2D implements Filter2D {

    private static final MedianFilter2D INSTANCE = new MedianFilter2D();

    private MedianFilter2D() {}

    public static MedianFilter2D instance() {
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

        double[] xs = Arrays.copyOf(s.xBuf, s.count);
        double[] ys = Arrays.copyOf(s.yBuf, s.count);
        Arrays.sort(xs);
        Arrays.sort(ys);
        double medianX, medianY;
        if (s.count % 2 == 1) {
            medianX = xs[s.count / 2];
            medianY = ys[s.count / 2];
        } else {
            medianX = (xs[s.count / 2 - 1] + xs[s.count / 2]) / 2.0;
            medianY = (ys[s.count / 2 - 1] + ys[s.count / 2]) / 2.0;
        }
        s.filteredX = medianX;
        s.filteredY = medianY;
        double dx = medianX - s.lastX;
        double dy = medianY - s.lastY;
        s.lastX = medianX;
        s.lastY = medianY;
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