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
        DefaultValue2D init = new DefaultValue2D(initX, initY, 0.0);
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
        double speed = Math.hypot(dx, dy);
        DefaultValue2D newValue = new DefaultValue2D(x, y, speed);
        return new RateLimiterFilter2D(newValue, maxStep, newLastX, newLastY);
    }
}