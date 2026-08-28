package top.kzre.smooth;

public class CableFilter1D extends Value1DWrapper implements Filter1D {

    private final double alpha;
    private final Value1D prevValue; // 上一次滤波输出（包含 input 和 value）

    private CableFilter1D(double alpha, Value1D value, Value1D prevValue) {
        super(value);
        this.alpha = alpha;
        this.prevValue = prevValue;
    }

    /**
     * 创建具有指定平滑因子和初始值的一阶低通滤波器。
     * 初始滤波输出等于初始值，因此初始速度为 0。
     */
    public static CableFilter1D newInstance(double alpha, double initialValue) {
        Value1D init = new DefaultValue1D(initialValue, initialValue);
        return new CableFilter1D(alpha, init, init);
    }

    @Override
    public CableFilter1D filter(double value) {
        double prevOut = prevValue.getValue();
        double out = prevOut + alpha * (value - prevOut);
        Value1D newValue = new DefaultValue1D(value, out);
        // 新的 prevValue 为旧的 value（即旧输入和旧输出）
        return new CableFilter1D(alpha, newValue, this.value);
    }
}