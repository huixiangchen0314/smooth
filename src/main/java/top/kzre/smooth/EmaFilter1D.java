package top.kzre.smooth;

public class EmaFilter1D implements Filter1D {

    private static final EmaFilter1D INSTANCE = new EmaFilter1D();

    private EmaFilter1D() {}

    public static EmaFilter1D instance() {
        return INSTANCE;
    }

    public static FilterState newState(double alpha, double initialValue) {
        return new State(alpha, initialValue);
    }

    @Override
    public double filter(double value, FilterState state) {
        State s = (State) state;
        s.last = s.alpha * value + (1.0 - s.alpha) * s.last;
        return s.last;
    }

    public static class State implements FilterState {
        final double alpha;
        double last;

        State(double alpha, double initial) {
            this.alpha = alpha;
            this.last = initial;
        }
    }
}