package top.kzre.smooth;

public class AdaptiveEmaFilter1D extends Value1DWrapper implements Filter1D {

    private final double baseAlpha;
    private final double sensitivity;

    public AdaptiveEmaFilter1D(double baseAlpha, double sensitivity, Value1D value) {
        super(value);
        this.baseAlpha = baseAlpha;
        this.sensitivity = sensitivity;
    }

    public static AdaptiveEmaFilter1D newInstance(double baseAlpha, double sensitivity) {
        return new AdaptiveEmaFilter1D(baseAlpha, sensitivity, DefaultValue1D.ZERO);
    }

    public static AdaptiveEmaFilter1D newInstance(double baseAlpha, double sensitivity, double initValue) {
        return new AdaptiveEmaFilter1D(baseAlpha, sensitivity, new DefaultValue1D(initValue, initValue));
    }

    @Override
    public AdaptiveEmaFilter1D filter(double value) {
        // 计算变化率，调整alpha
        double diff = Math.abs(value - this.value.getInput());
        double factor = Math.min(1.0, diff * sensitivity);
        double alpha = baseAlpha + (1.0 - baseAlpha) * factor; // 变化越大，alpha越大（响应快）
        double filtered = alpha * value + (1.0 - alpha) * this.value.getValue();

        return new AdaptiveEmaFilter1D(baseAlpha, sensitivity,
                new DefaultValue1D(value, filtered));
    }

}