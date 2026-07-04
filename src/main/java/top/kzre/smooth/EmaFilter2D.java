package top.kzre.smooth;

public class EmaFilter2D implements Filter2D {

    private static final EmaFilter2D INSTANCE = new EmaFilter2D();

    private EmaFilter2D() {}

    public static EmaFilter2D instance() {
        return INSTANCE;
    }

    public static FilterState newState(double alpha, double initX, double initY) {
        return new Ema2DState(alpha, initX, initY);
    }

    @Override
    public double filter(double x, double y, FilterState state) {
        Ema2DState s = (Ema2DState) state;
        double newX = s.emaX.alpha * x + (1 - s.emaX.alpha) * s.emaX.last;
        double newY = s.emaY.alpha * y + (1 - s.emaY.alpha) * s.emaY.last;
        s.emaX.last = newX;
        s.emaY.last = newY;
        s.filteredX = newX;
        s.filteredY = newY;
        return Math.hypot(newX - s.lastX, newY - s.lastY);
    }

    public static class Ema2DState implements FilterState {
        EmaFilter1D.State emaX, emaY;
        double filteredX, filteredY;
        double lastX, lastY;

        Ema2DState(double alpha, double initX, double initY) {
            this.emaX = new EmaFilter1D.State(alpha, initX);
            this.emaY = new EmaFilter1D.State(alpha, initY);
            this.lastX = initX;
            this.lastY = initY;
        }

        public double getFilteredX() { return filteredX; }
        public double getFilteredY() { return filteredY; }
    }
}