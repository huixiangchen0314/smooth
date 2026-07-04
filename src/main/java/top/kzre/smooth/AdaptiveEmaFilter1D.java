package top.kzre.smooth;

public class AdaptiveEmaFilter1D implements Filter1D {

    private static final AdaptiveEmaFilter1D INSTANCE = new AdaptiveEmaFilter1D();

    private AdaptiveEmaFilter1D() {}

    public static AdaptiveEmaFilter1D instance() {
        return INSTANCE;
    }


    public static FilterState newState(double baseAlpha, double sensitivity, double initialValue) {
        return new State(baseAlpha, sensitivity, initialValue);
    }

    @Override
    public double filter(double value, FilterState state) {
        State s = (State) state;
        // 计算变化率，调整alpha
        double diff = Math.abs(value - s.lastRaw);
        double factor = Math.min(1.0, diff * s.sensitivity);
        double alpha = s.baseAlpha + (1.0 - s.baseAlpha) * factor; // 变化越大，alpha越大（响应快）

        double filtered = alpha * value + (1.0 - alpha) * s.lastFiltered;
        s.lastRaw = value;
        s.lastFiltered = filtered;
        return filtered;
    }

    public static class State implements FilterState {
        final double baseAlpha;
        final double sensitivity;
        double lastRaw;
        double lastFiltered;

        State(double baseAlpha, double sensitivity, double initial) {
            this.baseAlpha = baseAlpha;
            this.sensitivity = sensitivity;
            this.lastRaw = initial;
            this.lastFiltered = initial;
        }
    }
}