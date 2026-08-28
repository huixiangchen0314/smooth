package top.kzre.smooth;

public class KalmanFilter1D extends Value1DWrapper implements Filter1D {

    private final double processNoise;
    private final double measurementNoise;
    private final double estimate;
    private final double error;
    private final Value1D prevValue; // 存储上一次的输入/输出（实际上用于历史，但这里用不上，保留用于兼容）

    private KalmanFilter1D(double processNoise, double measurementNoise,
                           Value1D value, double estimate, double error, Value1D prevValue) {
        super(value);
        this.processNoise = processNoise;
        this.measurementNoise = measurementNoise;
        this.estimate = estimate;
        this.error = error;
        this.prevValue = prevValue;
    }

    /**
     * 创建具有指定过程噪声、测量噪声、初始估计值和初始误差的卡尔曼滤波器。
     * 初始滤波输出等于初始估计值。
     */
    public static KalmanFilter1D newInstance(double processNoise, double measurementNoise,
                                             double initialEstimate, double initialError) {
        Value1D init = new DefaultValue1D(initialEstimate, initialEstimate);
        return new KalmanFilter1D(processNoise, measurementNoise, init, initialEstimate, initialError, init);
    }

    @Override
    public KalmanFilter1D filter(double value) {
        // 预测
        double predEstimate = estimate;
        double predError = error + processNoise;

        // 更新
        double gain = predError / (predError + measurementNoise);
        double newEstimate = predEstimate + gain * (value - predEstimate);
        double newError = (1.0 - gain) * predError;

        Value1D newValue = new DefaultValue1D(value, newEstimate);
        // 存储旧状态作为 prevValue（虽然未使用，但保留模式一致性）
        return new KalmanFilter1D(processNoise, measurementNoise, newValue, newEstimate, newError, this.value);
    }
}