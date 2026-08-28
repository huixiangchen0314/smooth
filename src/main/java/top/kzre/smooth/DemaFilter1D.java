package top.kzre.smooth;

public class DemaFilter1D extends Value1DWrapper implements Filter1D {

    private final double alpha;
    private final double ema1Prev;
    private final double ema2Prev;

    private DemaFilter1D(double alpha, Value1D value, double ema1Prev, double ema2Prev) {
        super(value);
        this.alpha = alpha;
        this.ema1Prev = ema1Prev;
        this.ema2Prev = ema2Prev;
    }

    /**
     * 创建具有指定平滑因子和初始值的 DEMA 滤波器。
     * 初始 ema1 = ema2 = initialValue，初始输出 = initialValue。
     */
    public static DemaFilter1D newInstance(double alpha, double initialValue) {
        Value1D init = new DefaultValue1D(initialValue, initialValue);
        return new DemaFilter1D(alpha, init, initialValue, initialValue);
    }

    @Override
    public DemaFilter1D filter(double value) {
        double ema1 = alpha * value + (1.0 - alpha) * ema1Prev;
        double ema2 = alpha * ema1 + (1.0 - alpha) * ema2Prev;
        double out = 2.0 * ema1 - ema2;
        Value1D newValue = new DefaultValue1D(value, out);
        return new DemaFilter1D(alpha, newValue, ema1, ema2);
    }
}