package top.kzre.smooth;

public class Value1DWrapper implements Value1D {
    protected final Value1D value;

    public Value1DWrapper(Value1D value) {
        this.value = value;
    }

    @Override
    public double getInput() {
        return value.getInput();
    }

    @Override
    public double getValue() {
        return value.getValue();
    }
}
