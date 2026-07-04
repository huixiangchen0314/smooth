package top.kzre.smooth;

public class RateLimiterFilter1D implements Filter1D {

    private static final RateLimiterFilter1D INSTANCE = new RateLimiterFilter1D();

    private RateLimiterFilter1D() {}

    public static RateLimiterFilter1D instance() {
        return INSTANCE;
    }

    public static FilterState newState(double maxStep) {
        return new State(maxStep, Double.NaN);
    }

    @Override
    public double filter(double value, FilterState state) {
        State s = (State) state;
        if (Double.isNaN(s.last)) {
            s.last = value;
            return value;
        }
        double step = value - s.last;
        if (step > s.maxStep) {
            s.last += s.maxStep;
        } else if (step < -s.maxStep) {
            s.last -= s.maxStep;
        } else {
            s.last = value;
        }
        return s.last;
    }

    public static class State implements FilterState {
        final double maxStep;
        double last;

        State(double maxStep, double initial) {
            this.maxStep = maxStep;
            this.last = initial;
        }
    }
}