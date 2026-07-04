package top.kzre.smooth;

public interface Filter2D {
    double filter(double x, double y, FilterState state);
}
