package top.kzre.smooth;

import lombok.Getter;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
@Getter
public class DefaultValue1D implements Value1D {
   private final double input;
   private final double value;

   public static final DefaultValue1D ZERO = new DefaultValue1D(0.0, 0.0);
}
