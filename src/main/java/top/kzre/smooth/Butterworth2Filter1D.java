package top.kzre.smooth;

public class Butterworth2Filter1D extends Value1DWrapper implements Filter1D {

    private final double b0, b1, b2, a1, a2;
    private final Value1D prevValue;

    private Butterworth2Filter1D(double b0, double b1, double b2, double a1, double a2,
                                 Value1D value,
                                 Value1D prevValue) {
        super(value);
        this.b0 = b0;
        this.b1 = b1;
        this.b2 = b2;
        this.a1 = a1;
        this.a2 = a2;
        this.prevValue = prevValue;
    }

    /**
     * 创建具有指定截止频率和采样率的新滤波器，初始状态全部归零。
     */
    public static Butterworth2Filter1D newInstance(double cutoff, double sampleRate) {
        return newInstance(cutoff, sampleRate, 0.0);
    }

    public static Butterworth2Filter1D newInstance(double cutoff, double sampleRate, double initialValue) {
        double w0 = 2.0 * Math.PI * cutoff / sampleRate;
        double cosw0 = Math.cos(w0);
        double sinw0 = Math.sin(w0);
        double alpha = sinw0 / (2.0 * 0.7071); // Q=0.7071
        double a0 = 1.0 + alpha;
        double b0 = ((1.0 - cosw0) / 2.0) / a0;
        double b1 = (1.0 - cosw0) / a0;
        double b2 = b0;
        double a1 = (-2.0 * cosw0) / a0;
        double a2 = (1.0 - alpha) / a0;

        Value1D initInputHist = new DefaultValue1D(initialValue, initialValue);
        Value1D initOutputHist = new DefaultValue1D(initialValue, initialValue);
        return new Butterworth2Filter1D(b0, b1, b2, a1, a2, initInputHist, initOutputHist);
    }

    @Override
    public Butterworth2Filter1D filter(double value) {
        // FilterState 参数已废弃，忽略
        double out = b0 * value + b1 * this.value.getInput() + b2 * prevValue.getInput() - a1 * this.value.getValue() - a2 * prevValue.getValue();

        // 新的最新输入/输出包装
        Value1D newValue = new DefaultValue1D(value, out);

        // 返回新实例，更新历史值
        return new Butterworth2Filter1D(b0, b1, b2, a1, a2,
                newValue, this.value);
    }
}