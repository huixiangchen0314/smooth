package top.kzre.smooth;

public class KalmanFilter1D implements Filter1D {

    public static FilterState newState(double processNoise, double measurementNoise,
                                       double initialEstimate, double initialError) {
        return new State(processNoise, measurementNoise, initialEstimate, initialError);
    }

    @Override
    public double filter(double value, FilterState state) {
        State s = (State) state;
        // 预测
        double predictedEstimate = s.estimate;
        double predictedError = s.error + s.processNoise;

        // 更新
        double gain = predictedError / (predictedError + s.measurementNoise);
        s.estimate = predictedEstimate + gain * (value - predictedEstimate);
        s.error = (1.0 - gain) * predictedError;

        return s.estimate;
    }

    public static class State implements FilterState {
        final double processNoise;
        final double measurementNoise;
        double estimate;
        double error;

        State(double pn, double mn, double est, double err) {
            this.processNoise = pn;
            this.measurementNoise = mn;
            this.estimate = est;
            this.error = err;
        }
    }
}