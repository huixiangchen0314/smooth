package top.kzre.smooth;

/**
 * 将任意两个 Filter1D 组合为 Filter2D，分别对 x 和 y 通道独立滤波。
 * 滤波结果通过 Value2D 接口获取（速度模长）及辅助方法获取滤波后坐标。
 */
public class CompositeFilter2D extends Value2DWrapper implements Filter2D {

    private final Filter1D fx;
    private final Filter1D fy;
    private final double prevFilteredX;
    private final double prevFilteredY;

    private CompositeFilter2D(Value2D value,
                              Filter1D fx,
                              Filter1D fy,
                              double prevFilteredX,
                              double prevFilteredY) {
        super(value);
        this.fx = fx;
        this.fy = fy;
        this.prevFilteredX = prevFilteredX;
        this.prevFilteredY = prevFilteredY;
    }



    /**
     * 创建组合滤波器的新实例，使用两个已经初始化好的一维滤波器。
     * 初始滤波输出等于初始输入，因此初始速度为 0。
     *
     * @param fx   已初始化的 x 通道滤波器（例如通过 newInstance 创建）
     * @param fy   已初始化的 y 通道滤波器
     * @param initX 初始 x 坐标（用于速度计算和 Value2D）
     * @param initY 初始 y 坐标
     * @return 新的组合滤波器实例
     */
    public static CompositeFilter2D newInstance(Filter1D fx, Filter1D fy,
                                                double initX, double initY) {
        // 注意：这里假设 fx 和 fy 都已经具有初始状态，其 getValue() 返回初始滤波输出。
        // 初始速度设置为 0，因为第一次滤波时 prevFiltered 等于初始输出。
        double initFilteredX = fx.getValue();
        double initFilteredY = fy.getValue();
        DefaultValue2D initValue = new DefaultValue2D(initX, initY, 0.0);
        return new CompositeFilter2D(initValue, fx, fy, initFilteredX, initFilteredY);
    }

    /**
     * 创建二维自适应 EMA 滤波器。
     */
    public static CompositeFilter2D newAdaptiveEma2D(double baseAlpha, double sensitivity,
                                                     double initX, double initY) {
        AdaptiveEmaFilter1D fx = AdaptiveEmaFilter1D.newInstance(baseAlpha, sensitivity, initX);
        AdaptiveEmaFilter1D fy = AdaptiveEmaFilter1D.newInstance(baseAlpha, sensitivity, initY);
        return newInstance(fx, fy, initX, initY);
    }

    /**
     * 创建二维巴特沃斯二阶滤波器。
     */
    public static CompositeFilter2D newButterworth2D(double cutoff, double sampleRate,
                                                     double initX, double initY) {
        Butterworth2Filter1D fx = Butterworth2Filter1D.newInstance(cutoff, sampleRate, initX);
        Butterworth2Filter1D fy = Butterworth2Filter1D.newInstance(cutoff, sampleRate, initY);
        return newInstance(fx, fy, initX, initY);
    }

    /**
     * 创建二维一阶低通（Cable）滤波器。
     */
    public static CompositeFilter2D newCable2D(double alpha,
                                               double initX, double initY) {
        CableFilter1D fx = CableFilter1D.newInstance(alpha, initX);
        CableFilter1D fy = CableFilter1D.newInstance(alpha, initY);
        return newInstance(fx, fy, initX, initY);
    }

    public static CompositeFilter2D newDema2D(double alpha,
                                              double initX, double initY) {
        DemaFilter1D fx = DemaFilter1D.newInstance(alpha, initX);
        DemaFilter1D fy = DemaFilter1D.newInstance(alpha, initY);
        return newInstance(fx, fy, initX, initY);
    }

    public static CompositeFilter2D newEma2D(double alpha,
                                             double initX, double initY) {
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

    public static CompositeFilter2D newGaussianWindow2D(int window, double sigma, double initX, double initY) {
        GaussianWindowFilter1D fx = GaussianWindowFilter1D.newInstance(window, sigma, initX);
        GaussianWindowFilter1D fy = GaussianWindowFilter1D.newInstance(window, sigma, initY);
        return newInstance(fx, fy, initX, initY);
    }

    @Override
    public CompositeFilter2D filter(double x, double y) {
        // 分别对两个通道滤波，得到新的一维滤波器实例
        Filter1D newFx = fx.filter(x);
        Filter1D newFy = fy.filter(y);

        double filteredX = newFx.getValue();
        double filteredY = newFy.getValue();
        double dx = filteredX - prevFilteredX;
        double dy = filteredY - prevFilteredY;
        double speed = Math.hypot(dx, dy);

        DefaultValue2D newValue = new DefaultValue2D(x, y, speed);
        return new CompositeFilter2D(newValue, newFx, newFy, filteredX, filteredY);
    }

    // 辅助方法：获取滤波后的坐标分量
    public double getFilteredX() { return fx.getValue(); }
    public double getFilteredY() { return fy.getValue(); }
}