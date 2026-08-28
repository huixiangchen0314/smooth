package top.kzre.smooth;

import java.util.Arrays;

public class MedianFilter1D extends Value1DWrapper implements Filter1D {

    private final int windowSize;
    private final double[] buffer;
    private final int index;
    private final int count;

    private MedianFilter1D(int windowSize, double[] buffer, int index, int count, Value1D value) {
        super(value);
        this.windowSize = windowSize;
        this.buffer = buffer;
        this.index = index;
        this.count = count;
    }

    /**
     * 创建具有指定窗口大小的中值滤波器。
     * 初始缓冲区全部为零，计数为0。
     */
    public static MedianFilter1D newInstance(int windowSize) {
        double[] buf = new double[windowSize];
        Value1D init = new DefaultValue1D(0.0, 0.0);
        return new MedianFilter1D(windowSize, buf, 0, 0, init);
    }
    public static MedianFilter1D newInstance(int windowSize, double initialValue) {
        double[] buf = new double[windowSize];
        Arrays.fill(buf, initialValue);
        Value1D init = new DefaultValue1D(initialValue, initialValue);
        return new MedianFilter1D(windowSize, buf, 0, windowSize, init);
    }

    @Override
    public MedianFilter1D filter(double value) {
        // 复制缓冲区
        double[] newBuf = Arrays.copyOf(buffer, windowSize);
        newBuf[index] = value;
        int newIndex = (index + 1) % windowSize;
        int newCount = count < windowSize ? count + 1 : windowSize;

        // 计算中值
        double[] sorted = Arrays.copyOf(newBuf, newCount);
        Arrays.sort(sorted);
        double median;
        if (newCount % 2 == 1) {
            median = sorted[newCount / 2];
        } else {
            median = (sorted[newCount / 2 - 1] + sorted[newCount / 2]) / 2.0;
        }

        Value1D newValue = new DefaultValue1D(value, median);
        return new MedianFilter1D(windowSize, newBuf, newIndex, newCount, newValue);
    }
}