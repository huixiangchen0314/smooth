package top.kzre.smooth;

public class AdaptiveEmaFilter2D implements Filter2D {

    private static final AdaptiveEmaFilter2D INSTANCE = new AdaptiveEmaFilter2D();

    private AdaptiveEmaFilter2D() {}

    public static AdaptiveEmaFilter2D instance() {
        return INSTANCE;
    }

    public static FilterState newState(double baseAlpha, double sensitivity, double initX, double initY) {
        AdaptiveEmaFilter1D.State ax = (AdaptiveEmaFilter1D.State) AdaptiveEmaFilter1D.newState(baseAlpha, sensitivity, initX);
        AdaptiveEmaFilter1D.State ay = (AdaptiveEmaFilter1D.State) AdaptiveEmaFilter1D.newState(baseAlpha, sensitivity, initY);
        return new AdEma2DState(ax, ay);
    }

    private final AdaptiveEmaFilter1D adEma = AdaptiveEmaFilter1D.instance();

    @Override
    public double filter(double x, double y, FilterState state) {
        AdEma2DState s = (AdEma2DState) state;
        double newX = adEma.filter(x, s.ax);
        double newY = adEma.filter(y, s.ay);
        s.filteredX = newX;
        s.filteredY = newY;
        double dx = newX - s.lastX;
        double dy = newY - s.lastY;
        s.lastX = newX;
        s.lastY = newY;
        return Math.hypot(dx, dy);
    }

    public static class AdEma2DState implements FilterState {
        AdaptiveEmaFilter1D.State ax, ay;
        double filteredX, filteredY;
        double lastX, lastY;

        AdEma2DState(AdaptiveEmaFilter1D.State ax, AdaptiveEmaFilter1D.State ay) {
            this.ax = ax;
            this.ay = ay;
        }

        public double getFilteredX() { return filteredX; }
        public double getFilteredY() { return filteredY; }
    }
}