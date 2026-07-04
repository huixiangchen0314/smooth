package top.kzre.smooth;

/**
 * 将任意两个 Filter1D 组合为 Filter2D，分别对 x 和 y 通道独立滤波。
 * 滤波后的坐标通过状态对象获取。
 */
public class CompositeFilter2D implements Filter2D {

    private final Filter1D filterX;
    private final Filter1D filterY;

    /**
     * 创建一个组合滤波器，调用者需要准备好两个一维滤波器的实例。
     * @param filterX 处理 x 坐标的滤波器
     * @param filterY 处理 y 坐标的滤波器
     */
    public CompositeFilter2D(Filter1D filterX, Filter1D filterY) {
        this.filterX = filterX;
        this.filterY = filterY;
    }

    /**
     * 创建组合滤波器的初始状态。
     * @param stateX x通道的一维滤波器状态（由对应一维滤波器的 create 方法生成）
     * @param stateY y通道的一维滤波器状态
     */
    public static FilterState newState(FilterState stateX, FilterState stateY) {
        return new CompositeState(stateX, stateY);
    }

    @Override
    public double filter(double x, double y, FilterState state) {
        CompositeState cs = (CompositeState) state;
        double newX = filterX.filter(x, cs.stateX);
        double newY = filterY.filter(y, cs.stateY);
        cs.filteredX = newX;
        cs.filteredY = newY;
        return Math.hypot(newX - cs.lastX, newY - cs.lastY); // 返回位移量
    }

    public static class CompositeState implements FilterState {
        FilterState stateX;
        FilterState stateY;
        double filteredX, filteredY;
        double lastX, lastY;

        CompositeState(FilterState sx, FilterState sy) {
            this.stateX = sx;
            this.stateY = sy;
            this.lastX = this.lastY = Double.NaN;
        }

        public double getFilteredX() { return filteredX; }
        public double getFilteredY() { return filteredY; }
    }
}