package top.kzre.smooth;

public class Value2DWrapper implements Value2D{
    private final Value2D innner;

    public Value2DWrapper(Value2D innner) {
        this.innner = innner;
    }

    @Override
    public double getInputX() {
        return innner.getInputX();
    }

    @Override
    public double getInputY() {
        return innner.getInputY();
    }

    @Override
    public double getValue() {
        return innner.getValue();
    }
}
