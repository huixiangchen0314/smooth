package top.kzre.smooth;

public class Butterworth2Filter1D implements Filter1D {

    private static final Butterworth2Filter1D INSTANCE = new Butterworth2Filter1D();

    private Butterworth2Filter1D() {}

    public static Butterworth2Filter1D instance() {
        return INSTANCE;
    }

    public static FilterState newState(double cutoff, double sampleRate) {
        return new State(cutoff, sampleRate);
    }

    @Override
    public double filter(double value, FilterState state) {
        State s = (State) state;
        double out = s.b0 * value + s.b1 * s.x1 + s.b2 * s.x2
                - s.a1 * s.y1 - s.a2 * s.y2;
        s.x2 = s.x1;
        s.x1 = value;
        s.y2 = s.y1;
        s.y1 = out;
        return out;
    }

    public static class State implements FilterState {
        final double b0, b1, b2, a1, a2;
        double x1, x2, y1, y2;

        State(double cutoff, double sampleRate) {
            double w0 = 2.0 * Math.PI * cutoff / sampleRate;
            double cosw0 = Math.cos(w0);
            double sinw0 = Math.sin(w0);
            double alpha = sinw0 / (2.0 * 0.7071); // Q=0.7071 (Butterworth)

            double a0 = 1.0 + alpha;
            this.b0 = ((1.0 - cosw0) / 2.0) / a0;
            this.b1 = (1.0 - cosw0) / a0;
            this.b2 = this.b0;
            this.a1 = (-2.0 * cosw0) / a0;
            this.a2 = (1.0 - alpha) / a0;

            this.x1 = 0.0;
            this.x2 = 0.0;
            this.y1 = 0.0;
            this.y2 = 0.0;
        }
    }
}