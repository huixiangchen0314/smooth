package top.kzre.smooth;

public class Butterworth2Filter2D implements Filter2D {

    private static final Butterworth2Filter2D INSTANCE = new Butterworth2Filter2D();

    private Butterworth2Filter2D() {}

    public static Butterworth2Filter2D instance() {
        return INSTANCE;
    }

    public static FilterState newState(double cutoff, double sampleRate) {
        Butterworth2Filter1D.State bx = (Butterworth2Filter1D.State) Butterworth2Filter1D.newState(cutoff, sampleRate);
        Butterworth2Filter1D.State by = (Butterworth2Filter1D.State) Butterworth2Filter1D.newState(cutoff, sampleRate);
        return new Bw2DState(bx, by);
    }

    @Override
    public double filter(double x, double y, FilterState state) {
        Bw2DState s = (Bw2DState) state;
        Butterworth2Filter1D bw = Butterworth2Filter1D.instance();
        double newX = bw.filter(x, s.bx);
        double newY = bw.filter(y, s.by);
        s.filteredX = newX;
        s.filteredY = newY;
        double dx = newX - s.lastX;
        double dy = newY - s.lastY;
        s.lastX = newX;
        s.lastY = newY;
        return Math.hypot(dx, dy);
    }

    public static class Bw2DState implements FilterState {
        Butterworth2Filter1D.State bx, by;
        double filteredX, filteredY;
        double lastX, lastY;

        Bw2DState(Butterworth2Filter1D.State bx, Butterworth2Filter1D.State by) {
            this.bx = bx;
            this.by = by;
        }

        public double getFilteredX() { return filteredX; }
        public double getFilteredY() { return filteredY; }
    }
}