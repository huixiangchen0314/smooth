package top.kzre.smooth;

/**
 * 滤波器接口
 */
public interface Filter1D {
    double filter(double value, FilterState state);
}
