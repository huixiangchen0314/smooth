package top.kzre.smooth;

import java.util.Arrays;

public class TriangularWmaFilter1D extends Value1DWrapper implements Filter1D {

    private final int windowSize;
    private final double[] buffer;
    private final int index;
    private final int count;

    private TriangularWmaFilter1D(int windowSize, double[] buffer, int index, int count, Value1D value) {
        super(value);
        this.windowSize = windowSize;
        this.buffer = buffer;
        this.index = index;
        this.count = count;
    }

    public static TriangularWmaFilter1D newInstance(int windowSize) {
        return newInstance(windowSize, 0.0);
    }

    public static TriangularWmaFilter1D newInstance(int windowSize, double initialValue) {
        double[] buf = new double[windowSize];
        Arrays.fill(buf, initialValue);
        Value1D init = new DefaultValue1D(initialValue, initialValue);
        return new TriangularWmaFilter1D(windowSize, buf, 0, windowSize, init);
    }

    @Override
    public TriangularWmaFilter1D filter(double value) {
        double[] newBuf = Arrays.copyOf(buffer, windowSize);
        newBuf[index] = value;
        int newIndex = (index + 1) % windowSize;
        int newCount = count < windowSize ? count + 1 : windowSize;

        double weightedSum = 0.0;
        double weightSum = 0.0;
        // 按逆序取数据（最近的在最后），权重从1递增
        for (int i = 0; i < newCount; i++) {
            int idx = (newIndex - 1 - i + windowSize) % windowSize;
            double w = i + 1;
            weightedSum += w * newBuf[idx];
            weightSum += w;
        }
        double avg = weightedSum / weightSum;

        Value1D newValue = new DefaultValue1D(value, avg);
        return new TriangularWmaFilter1D(windowSize, newBuf, newIndex, newCount, newValue);
    }
}