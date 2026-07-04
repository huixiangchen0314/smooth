package top.kzre.smooth;

public class GaussianWindowFilter2D implements Filter2D {

    private final int window;
    private final double[] weights; // 预计算的权重（对称，最新点对应中心）

    public GaussianWindowFilter2D(int window, double sigma) {
        this.window = window;
        this.weights = new double[window];
        double sum = 0;
        int half = window / 2;
        for (int i = 0; i < window; i++) {
            int offset = i - half;
            weights[i] = Math.exp(-0.5 * (offset * offset) / (sigma * sigma));
            sum += weights[i];
        }
        for (int i = 0; i < window; i++) {
            weights[i] /= sum;
        }
    }

    public static FilterState newState(int window) {
        return new State(window);
    }

    @Override
    public double filter(double x, double y, FilterState filterState) {
        State s = (State) filterState;
        // 循环缓冲区
        s.xBuf[s.index] = x;
        s.yBuf[s.index] = y;
        s.index = (s.index + 1) % s.window;
        if (s.count < s.window) s.count++;

        // 二维加权平均
        double weightedX = 0, weightedY = 0;
        double weightSum = 0;
        int used = s.count;
        for (int i = 0; i < used; i++) {
            // 从最新到最旧遍历
            int idx = (s.index - 1 - i + s.window) % s.window;
            double w = weights[window - 1 - i]; // 最新点对应最大权重
            weightedX += w * s.xBuf[idx];
            weightedY += w * s.yBuf[idx];
            weightSum += w;
        }
        double newX = weightedX / weightSum;
        double newY = weightedY / weightSum;
        s.filteredX = newX;
        s.filteredY = newY;
        double dx = newX - s.lastX;
        double dy = newY - s.lastY;
        s.lastX = newX;
        s.lastY = newY;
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