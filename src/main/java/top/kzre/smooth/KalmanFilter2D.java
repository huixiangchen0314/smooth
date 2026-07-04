package top.kzre.smooth;

public class KalmanFilter2D implements Filter2D {

    /**
     * @param processNoise    过程噪声（加速度的不确定性）
     * @param measurementNoise 测量噪声（位置不确定性）
     * @param initX, initY    初始位置
     * @param initVx, initVy  初始速度（通常为0）
     * @param initError       初始协方差对角值
     */
    public static FilterState newState(double processNoise, double measurementNoise,
                                       double initX, double initY,
                                       double initVx, double initVy,
                                       double initError) {
        return new State(processNoise, measurementNoise, initX, initY, initVx, initVy, initError);
    }

    @Override
    public double filter(double x, double y, FilterState filterState) {
        State s = (State) filterState;
        // 预测：x = F * x, P = F * P * F' + Q
        // 状态向量 [x, y, vx, vy]^T
        s.xPred = s.x + s.vx;  // 假设 dt=1 (归一化时间步)
        s.yPred = s.y + s.vy;
        // 速度保持不变（恒定速度模型）
        // 协方差预测（简化，仅对角线元素）
        double pXX = s.pXX + s.processNoise;
        double pYY = s.pYY + s.processNoise;
        double pVxVx = s.pVxVx + s.processNoise;
        double pVyVy = s.pVyVy + s.processNoise;
        // 忽略交叉项以简化（实际应用中也可以加入）

        // 更新：K = P * H' * (H * P * H' + R)^{-1}
        double kX = pXX / (pXX + s.measurementNoise);
        double kY = pYY / (pYY + s.measurementNoise);

        s.x = s.xPred + kX * (x - s.xPred);
        s.y = s.yPred + kY * (y - s.yPred);
        // 速度更新（使用位置残差修正，可加阻尼）
        s.vx = s.vx + kX * (x - s.xPred) * 0.1;  // 简单耦合
        s.vy = s.vy + kY * (y - s.yPred) * 0.1;

        // 更新协方差
        s.pXX = (1 - kX) * pXX;
        s.pYY = (1 - kY) * pYY;
        s.pVxVx = (1 - kX * 0.1) * pVxVx;   // 同理简化
        s.pVyVy = (1 - kY * 0.1) * pVyVy;

        // 返回本次位移大小
        double dx = s.x - s.lastX;
        double dy = s.y - s.lastY;
        s.lastX = s.x;
        s.lastY = s.y;
        s.filteredX = s.x;
        s.filteredY = s.y;
        return Math.hypot(dx, dy);
    }

    public static class State implements FilterState {
        final double processNoise, measurementNoise;
        double x, y, vx, vy;           // 状态
        double xPred, yPred;           // 预测位置
        double pXX, pYY, pVxVx, pVyVy; // 协方差对角
        double filteredX, filteredY;
        double lastX, lastY;

        State(double processNoise, double measurementNoise,
              double initX, double initY, double initVx, double initVy, double initError) {
            this.processNoise = processNoise;
            this.measurementNoise = measurementNoise;
            this.x = initX;
            this.y = initY;
            this.vx = initVx;
            this.vy = initVy;
            this.pXX = initError;
            this.pYY = initError;
            this.pVxVx = initError;
            this.pVyVy = initError;
            this.filteredX = initX;
            this.filteredY = initY;
            this.lastX = initX;
            this.lastY = initY;
        }
        public double getFilteredX() { return filteredX; }
        public double getFilteredY() { return filteredY; }
    }
}