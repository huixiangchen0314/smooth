package top.kzre.smooth;

public class TriangularWmaFilter2D implements Filter2D {

    private static final TriangularWmaFilter2D INSTANCE = new TriangularWmaFilter2D();

    private TriangularWmaFilter2D() {}

    public static TriangularWmaFilter2D instance() {
        return INSTANCE;
    }

    public static FilterState newState(int windowSize) {
        TriangularWmaFilter1D.State sx = (TriangularWmaFilter1D.State) TriangularWmaFilter1D.newState(windowSize);
        TriangularWmaFilter1D.State sy = (TriangularWmaFilter1D.State) TriangularWmaFilter1D.newState(windowSize);
        return new Tri2DState(sx, sy);
    }

    @Override
    public double filter(double x, double y, FilterState state) {
        Tri2DState s = (Tri2DState) state;
        TriangularWmaFilter1D tri = TriangularWmaFilter1D.instance();
        double newX = tri.filter(x, s.sx);
        double newY = tri.filter(y, s.sy);
        s.filteredX = newX;
        s.filteredY = newY;
        double dx = newX - s.lastX;
        double dy = newY - s.lastY;
        s.lastX = newX;
        s.lastY = newY;
        return Math.hypot(dx, dy);
    }

    public static class Tri2DState implements FilterState {
        TriangularWmaFilter1D.State sx, sy;
        double filteredX, filteredY;
        double lastX, lastY;

        Tri2DState(TriangularWmaFilter1D.State sx, TriangularWmaFilter1D.State sy) {
            this.sx = sx;
            this.sy = sy;
        }

        public double getFilteredX() { return filteredX; }
        public double getFilteredY() { return filteredY; }
    }
}