package top.kzre.smooth;

import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public final class CompositeValue2D implements Value2D {
    private final Value1D x;
    private final Value1D y;

    @Override
    public double getInputX() {
       return x.getInput();
    }

    @Override
    public double getInputY() {
        return y.getInput();
    }

    @Override
    public double getX() {
        return x.getValue();
    }

    @Override
    public double getY() {
       return y.getValue();
    }
}
