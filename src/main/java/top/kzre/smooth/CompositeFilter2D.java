package top.kzre.smooth;

/**
 * 将任意两个 Filter1D 组合为 Filter2D，分别对 x 和 y 通道独立滤波。
 * 滤波后的坐标通过 {@link Value2D#getX()} 和 {@link Value2D#getY()} 获取。
 * 该类是不可变且线程安全的。
 */
public class CompositeFilter2D extends Value2DWrapper implements Filter2D {

    private final Filter1D fx;
    private final Filter1D fy;

    private CompositeFilter2D(Value2D value, Filter1D fx, Filter1D fy) {
        super(value);
        this.fx = fx;
        this.fy = fy;
    }

    // ==================== 通用组合工厂 ====================

    /**
     * 使用两个已初始化的一维滤波器创建二维滤波器。
     *
     * @param fx     x 通道滤波器（已含初始状态）
     * @param fy     y 通道滤波器（已含初始状态）
     * @param initX  初始 x 坐标（用于初始化 Value2D 的输入和输出）
     * @param initY  初始 y 坐标
     * @return 组合滤波器实例
     */
    public static CompositeFilter2D newInstance(Filter1D fx, Filter1D fy,
                                                double initX, double initY) {
        double filteredX = fx.getValue(); // 一维滤波器已用 initX 初始化，输出 = initX
        double filteredY = fy.getValue();
        DefaultValue2D initValue = new DefaultValue2D(initX, initY, filteredX, filteredY);
        return new CompositeFilter2D(initValue, fx, fy);
    }

    // ==================== 便捷工厂方法 ====================

    public static CompositeFilter2D newAdaptiveEma2D(double baseAlpha, double sensitivity,
                                                     double initX, double initY) {
        AdaptiveEmaFilter1D fx = AdaptiveEmaFilter1D.newInstance(baseAlpha, sensitivity, initX);
        AdaptiveEmaFilter1D fy = AdaptiveEmaFilter1D.newInstance(baseAlpha, sensitivity, initY);
        return newInstance(fx, fy, initX, initY);
    }

    public static CompositeFilter2D newButterworth2D(double cutoff, double sampleRate,
                                                     double initX, double initY) {
        Butterworth2Filter1D fx = Butterworth2Filter1D.newInstance(cutoff, sampleRate, initX);
        Butterworth2Filter1D fy = Butterworth2Filter1D.newInstance(cutoff, sampleRate, initY);
        return newInstance(fx, fy, initX, initY);
    }

    public static CompositeFilter2D newCable2D(double alpha, double initX, double initY) {
        CableFilter1D fx = CableFilter1D.newInstance(alpha, initX);
        CableFilter1D fy = CableFilter1D.newInstance(alpha, initY);
        return newInstance(fx, fy, initX, initY);
    }

    public static CompositeFilter2D newDema2D(double alpha, double initX, double initY) {
        DemaFilter1D fx = DemaFilter1D.newInstance(alpha, initX);
        DemaFilter1D fy = DemaFilter1D.newInstance(alpha, initY);
        return newInstance(fx, fy, initX, initY);
    }

    public static CompositeFilter2D newEma2D(double alpha, double initX, double initY) {
        EmaFilter1D fx = EmaFilter1D.newInstance(alpha, initX);
        EmaFilter1D fy = EmaFilter1D.newInstance(alpha, initY);
        return newInstance(fx, fy, initX, initY);
    }

    public static CompositeFilter2D newKalman2D(double processNoise, double measurementNoise,
                                                double initX, double initY, double initError) {
        KalmanFilter1D fx = KalmanFilter1D.newInstance(processNoise, measurementNoise, initX, initError);
        KalmanFilter1D fy = KalmanFilter1D.newInstance(processNoise, measurementNoise, initY, initError);
        return newInstance(fx, fy, initX, initY);
    }

    public static CompositeFilter2D newMedian2D(int windowSize, double initX, double initY) {
        MedianFilter1D fx = MedianFilter1D.newInstance(windowSize, initX);
        MedianFilter1D fy = MedianFilter1D.newInstance(windowSize, initY);
        return newInstance(fx, fy, initX, initY);
    }

    /**
     * 各轴独立速率限制器（组合方式）。
     * 如需按总位移长度限制，请使用独立的 {@link RateLimiterFilter2D}。
     */
    public static CompositeFilter2D newRateLimiter2D(double maxStep, double initX, double initY) {
        RateLimiterFilter1D fx = RateLimiterFilter1D.newInstance(maxStep, initX);
        RateLimiterFilter1D fy = RateLimiterFilter1D.newInstance(maxStep, initY);
        return newInstance(fx, fy, initX, initY);
    }

    public static CompositeFilter2D newSma2D(int windowSize, double initX, double initY) {
        SmaFilter1D fx = SmaFilter1D.newInstance(windowSize, initX);
        SmaFilter1D fy = SmaFilter1D.newInstance(windowSize, initY);
        return newInstance(fx, fy, initX, initY);
    }

    public static CompositeFilter2D newTriangularWma2D(int windowSize, double initX, double initY) {
        TriangularWmaFilter1D fx = TriangularWmaFilter1D.newInstance(windowSize, initX);
        TriangularWmaFilter1D fy = TriangularWmaFilter1D.newInstance(windowSize, initY);
        return newInstance(fx, fy, initX, initY);
    }

    public static CompositeFilter2D newGaussianWindow2D(int window, double sigma,
                                                        double initX, double initY) {
        GaussianWindowFilter1D fx = GaussianWindowFilter1D.newInstance(window, sigma, initX);
        GaussianWindowFilter1D fy = GaussianWindowFilter1D.newInstance(window, sigma, initY);
        return newInstance(fx, fy, initX, initY);
    }

    // ==================== Filter2D 实现 ====================

    @Override
    public CompositeFilter2D filter(double x, double y) {
        Filter1D newFx = fx.filter(x);
        Filter1D newFy = fy.filter(y);
        double filteredX = newFx.getValue();
        double filteredY = newFy.getValue();
        DefaultValue2D newValue = new DefaultValue2D(x, y, filteredX, filteredY);
        return new CompositeFilter2D(newValue, newFx, newFy);
    }

}