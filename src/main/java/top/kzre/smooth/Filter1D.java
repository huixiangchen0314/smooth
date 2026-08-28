package top.kzre.smooth;

/**
 * 滤波器接口
 */
public interface Filter1D extends Value1D {
    Filter1D filter(double value);
}
