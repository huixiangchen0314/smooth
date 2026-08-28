package top.kzre.smooth;

import java.util.Arrays;

public class SmaFilter1D extends Value1DWrapper implements Filter1D {

    private final int windowSize;
    private final double[] buffer;
    private final int index;
    private final int count;

    private SmaFilter1D(int windowSize, double[] buffer, int index, int count, Value1D value) {
        super(value);
        this.windowSize = windowSize;
        this.buffer = buffer;
        this.index = index;
        this.count = count;
    }

    public static SmaFilter1D newInstance(int windowSize) {
        return newInstance(windowSize, 0.0);
    }

    public static SmaFilter1D newInstance(int windowSize, double initialValue) {
        double[] buf = new double[windowSize];
        Arrays.fill(buf, initialValue);
        Value1D init = new DefaultValue1D(initialValue, initialValue);
        // 初始 count = windowSize，缓冲区全部填充 initialValue，因此输出 initialValue
        return new SmaFilter1D(windowSize, buf, 0, windowSize, init);
    }

    @Override
    public SmaFilter1D filter(double value) {
        double[] newBuf = Arrays.copyOf(buffer, windowSize);
        newBuf[index] = value;
        int newIndex = (index + 1) % windowSize;
        int newCount = count < windowSize ? count + 1 : windowSize;

        double sum = 0.0;
        for (int i = 0; i < newCount; i++) {
            sum += newBuf[i];
        }
        double avg = sum / newCount;

        Value1D newValue = new DefaultValue1D(value, avg);
        return new SmaFilter1D(windowSize, newBuf, newIndex, newCount, newValue);
    }
}