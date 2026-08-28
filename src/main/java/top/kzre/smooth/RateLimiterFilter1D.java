package top.kzre.smooth;

public class RateLimiterFilter1D extends Value1DWrapper implements Filter1D {

    private final double maxStep;
    private final Value1D prevValue; // 存储上一次的完整状态（输入/输出），使用 getValue() 获取上一次输出

    private RateLimiterFilter1D(double maxStep, Value1D value, Value1D prevValue) {
        super(value);
        this.maxStep = maxStep;
        this.prevValue = prevValue;
    }

    public static RateLimiterFilter1D newInstance(double maxStep, double initialValue) {
        Value1D init = new DefaultValue1D(initialValue, initialValue);
        return new RateLimiterFilter1D(maxStep, init, init);
    }

    @Override
    public RateLimiterFilter1D filter(double value) {
        double lastOut = prevValue.getValue();
        double step = value - lastOut;
        double out;
        if (step > maxStep) {
            out = lastOut + maxStep;
        } else if (step < -maxStep) {
            out = lastOut - maxStep;
        } else {
            out = value;
        }
        Value1D newValue = new DefaultValue1D(value, out);
        return new RateLimiterFilter1D(maxStep, newValue, this.value);
    }
}