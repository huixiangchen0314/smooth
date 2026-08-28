package top.kzre.smooth;

public class RateLimiterFilter2D extends Value2DWrapper implements Filter2D {

    private final double maxStep;
    private final double lastX;
    private final double lastY;

    private RateLimiterFilter2D(Value2D value,
                                double maxStep,
                                double lastX, double lastY) {
        super(value);
        this.maxStep = maxStep;
        this.lastX = lastX;
        this.lastY = lastY;
    }

    public static RateLimiterFilter2D newInstance(double maxStep, double initX, double initY) {
        // 初始滤波输出等于初始输入
        DefaultValue2D init = new DefaultValue2D(initX, initY, initX, initY);
        return new RateLimiterFilter2D(init, maxStep, initX, initY);
    }

    @Override
    public RateLimiterFilter2D filter(double x, double y) {
        double dx = x - lastX;
        double dy = y - lastY;
        double dist = Math.hypot(dx, dy);
        if (dist > maxStep) {
            double factor = maxStep / dist;
            dx *= factor;
            dy *= factor;
        }
        double newLastX = lastX + dx;
        double newLastY = lastY + dy;
        // 新的 Value2D：输入为 (x,y)，滤波输出为 (newLastX, newLastY)
        DefaultValue2D newValue = new DefaultValue2D(x, y, newLastX, newLastY);
        return new RateLimiterFilter2D(newValue, maxStep, newLastX, newLastY);
    }
}