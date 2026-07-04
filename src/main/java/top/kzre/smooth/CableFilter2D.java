package top.kzre.smooth;

public class CableFilter2D implements Filter2D {
    private static final CableFilter2D INSTANCE = new CableFilter2D();

    private CableFilter2D() {}

    public static CableFilter2D instance() {
        return INSTANCE;
    }


    public static FilterState newState(double alpha) {
        return new CableState(alpha);
    }

    @Override
    public double filter(double x, double y, FilterState state) {
        CableState s = (CableState) state;
        if (Double.isNaN(s.filteredX)) {
            s.filteredX = x;
            s.filteredY = y;
            s.dx = 0;
            s.dy = 0;
        } else {
            s.filteredX = s.filteredX + s.alpha * (x - s.filteredX);
            s.filteredY = s.filteredY + s.alpha * (y - s.filteredY);
            s.dx = s.filteredX - s.lastFilteredX;
            s.dy = s.filteredY - s.lastFilteredY;
        }
        s.lastFilteredX = s.filteredX;
        s.lastFilteredY = s.filteredY;
        return Math.hypot(s.dx, s.dy);
    }

    public static class CableState implements FilterState {
        final double alpha;
        double filteredX, filteredY;
        double lastFilteredX, lastFilteredY;
        double dx, dy;

        CableState(double alpha) {
            this.alpha = alpha;
            this.filteredX = Double.NaN;
            this.filteredY = Double.NaN;
        }

        public double getFilteredX() { return filteredX; }
        public double getFilteredY() { return filteredY; }
    }
}