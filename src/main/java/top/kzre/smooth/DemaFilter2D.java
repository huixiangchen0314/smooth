package top.kzre.smooth;

public class DemaFilter2D implements Filter2D {

    private static final DemaFilter2D INSTANCE = new DemaFilter2D();

    private DemaFilter2D() {}

    public static DemaFilter2D instance() {
        return INSTANCE;
    }

    public static FilterState newState(double alpha, double initX, double initY) {
        DemaFilter1D.State dx = (DemaFilter1D.State) DemaFilter1D.newState(alpha, initX);
        DemaFilter1D.State dy = (DemaFilter1D.State) DemaFilter1D.newState(alpha, initY);
        return new Dema2DState(dx, dy);
    }

    @Override
    public double filter(double x, double y, FilterState state) {
        Dema2DState s = (Dema2DState) state;
        DemaFilter1D dema = DemaFilter1D.instance();
        double newX = dema.filter(x, s.dx);
        double newY = dema.filter(y, s.dy);
        s.filteredX = newX;
        s.filteredY = newY;
        double ddx = newX - s.lastX;
        double ddy = newY - s.lastY;
        s.lastX = newX;
        s.lastY = newY;
        return Math.hypot(ddx, ddy);
    }

    public static class Dema2DState implements FilterState {
        DemaFilter1D.State dx, dy;
        double filteredX, filteredY;
        double lastX, lastY;

        Dema2DState(DemaFilter1D.State dx, DemaFilter1D.State dy) {
            this.dx = dx;
            this.dy = dy;
        }

        public double getFilteredX() { return filteredX; }
        public double getFilteredY() { return filteredY; }
    }
}