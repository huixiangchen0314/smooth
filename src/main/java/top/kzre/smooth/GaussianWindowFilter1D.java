package top.kzre.smooth;

import java.util.Arrays;

public class GaussianWindowFilter1D extends Value1DWrapper implements Filter1D {

    private final int windowSize;
    private final double[] weights;
    private final double[] buffer;
    private final int index;
    private final int count;

    private GaussianWindowFilter1D(int windowSize, double[] weights,
                                   double[] buffer, int index, int count,
                                   Value1D value) {
        super(value);
        this.windowSize = windowSize;
        this.weights = weights;
        this.buffer = buffer;
        this.index = index;
        this.count = count;
    }

    public static GaussianWindowFilter1D newInstance(int window, double sigma) {
        return newInstance(window, sigma, 0.0);
    }

    public static GaussianWindowFilter1D newInstance(int window, double sigma, double initialValue) {
        double[] weights = new double[window];
        double sum = 0;
        int half = window / 2;
        for (int i = 0; i < window; i++) {
            int offset = i - half;
            weights[i] = Math.exp(-0.5 * (offset * offset) / (sigma * sigma));
            sum += weights[i];
        }
        for (int i = 0; i < window; i++) {
            weights[i] /= sum;
        }

        double[] buf = new double[window];
        Arrays.fill(buf, initialValue);
        Value1D init = new DefaultValue1D(initialValue, initialValue);
        return new GaussianWindowFilter1D(window, weights, buf, 0, window, init);
    }

    @Override
    public GaussianWindowFilter1D filter(double value) {
        double[] newBuf = Arrays.copyOf(buffer, windowSize);
        newBuf[index] = value;
        int newIndex = (index + 1) % windowSize;
        int newCount = count < windowSize ? count + 1 : windowSize;

        double weightedSum = 0.0;
        double weightSum = 0.0;
        for (int i = 0; i < newCount; i++) {
            int idx = (newIndex - 1 - i + windowSize) % windowSize;
            double w = weights[windowSize - 1 - i];
            weightedSum += w * newBuf[idx];
            weightSum += w;
        }
        double avg = weightedSum / weightSum;

        Value1D newValue = new DefaultValue1D(value, avg);
        return new GaussianWindowFilter1D(windowSize, weights, newBuf, newIndex, newCount, newValue);
    }
}