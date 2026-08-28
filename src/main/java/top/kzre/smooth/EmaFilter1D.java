package top.kzre.smooth;

public class EmaFilter1D extends Value1DWrapper implements Filter1D {

    private final double alpha;
    private final Value1D prevValue; // 存储上一次的输入和输出（主要使用 prevValue.getValue() 作为上一次输出）

    private EmaFilter1D(double alpha, Value1D value, Value1D prevValue) {
        super(value);
        this.alpha = alpha;
        this.prevValue = prevValue;
    }

    /**
     * 创建具有指定平滑因子和初始值的 EMA 滤波器。
     * 初始滤波输出等于初始值。
     */
    public static EmaFilter1D newInstance(double alpha, double initialValue) {
        Value1D init = new DefaultValue1D(initialValue, initialValue);
        return new EmaFilter1D(alpha, init, init);
    }

    @Override
    public EmaFilter1D filter(double value) {
        double prevOut = prevValue.getValue();
        double out = alpha * value + (1.0 - alpha) * prevOut;
        Value1D newValue = new DefaultValue1D(value, out);
        // 新的 prevValue 为旧的 value（即旧输入/输出）
        return new EmaFilter1D(alpha, newValue, this.value);
    }
}