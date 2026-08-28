package top.kzre.smooth;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class DefaultValue2D implements Value2D {
    private final double inputX;
    private final double inputY;
    private final double x;
    private final double y;

    public static final DefaultValue2D ZERO = new DefaultValue2D(0.0, 0.0, 0.0, 0.0);
}