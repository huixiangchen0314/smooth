package top.kzre.smooth;

public class Value2DWrapper implements Value2D {
    protected final Value2D inner;

    public Value2DWrapper(Value2D inner) {
        this.inner = inner;
    }

    @Override
    public double getInputX() { return inner.getInputX(); }
    @Override
    public double getInputY() { return inner.getInputY(); }
    @Override
    public double getX() { return inner.getX(); }
    @Override
    public double getY() { return inner.getY(); }
}