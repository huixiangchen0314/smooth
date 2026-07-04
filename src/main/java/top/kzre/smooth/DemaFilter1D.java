package top.kzre.smooth;

public class DemaFilter1D implements Filter1D {

    private static final DemaFilter1D INSTANCE = new DemaFilter1D();

    private DemaFilter1D() {}

    public static DemaFilter1D instance() {
        return INSTANCE;
    }


    public static FilterState newState(double alpha, double initialValue) {
        return new State(alpha, initialValue);
    }

    @Override
    public double filter(double value, FilterState state) {
        State s = (State) state;
        // 第一层EMA
        s.ema1 = s.alpha * value + (1.0 - s.alpha) * s.ema1;
        // 第二层EMA（对ema1再次平滑）
        s.ema2 = s.alpha * s.ema1 + (1.0 - s.alpha) * s.ema2;
        // DEMA = 2*EMA1 - EMA2
        return 2.0 * s.ema1 - s.ema2;
    }

    public static class State implements FilterState {
        final double alpha;
        double ema1;
        double ema2;

        State(double alpha, double initial) {
            this.alpha = alpha;
            this.ema1 = initial;
            this.ema2 = initial;
        }
    }
}