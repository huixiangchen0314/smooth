package top.kzre.smooth;

public class RateLimiterFilter2D implements Filter2D {

    private static final RateLimiterFilter2D INSTANCE = new RateLimiterFilter2D();

    private RateLimiterFilter2D() {}

    public static RateLimiterFilter2D instance() {
        return INSTANCE;
    }

    public static FilterState newState(double maxStep) {
        return new Rate2DState(maxStep);
    }

    @Override
    public double filter(double x, double y, FilterState state) {
        Rate2DState s = (Rate2DState) state;
        if (Double.isNaN(s.lastX)) {
            s.lastX = x;
            s.lastY = y;
            s.filteredX = x;
            s.filteredY = y;
            return 0.0;
        }
        double dx = x - s.lastX;
        double dy = y - s.lastY;
        double dist = Math.hypot(dx, dy);
        if (dist > s.maxStep) {
            double factor = s.maxStep / dist;
            dx *= factor;
            dy *= factor;
        }
        s.lastX += dx;
        s.lastY += dy;
        s.filteredX = s.lastX;
        s.filteredY = s.lastY;
        return Math.hypot(dx, dy);
    }

    public static class Rate2DState implements FilterState {
        final double maxStep;
        double lastX, lastY;
        double filteredX, filteredY;

        Rate2DState(double maxStep) {
            this.maxStep = maxStep;
            this.lastX = Double.NaN;
            this.lastY = Double.NaN;
        }

        public double getFilteredX() { return filteredX; }
        public double getFilteredY() { return filteredY; }
    }
}