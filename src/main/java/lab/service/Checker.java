package lab.service;

import jakarta.enterprise.context.ApplicationScoped;
import lab.model.AreaVersion;
import lab.model.Point;

@ApplicationScoped
public class Checker {
  public boolean isHit(Point point, AreaVersion area) {
    double x = point.x() - area.getDx();
    double y = point.y() - area.getDy();
    if (area.getAngle() % 360 == 0) {
      return contains(x, y, point.r());
    }

    double angle = Math.toRadians(area.getAngle());
    double cos = Math.cos(angle);
    double sin = Math.sin(angle);
    double localX = x * cos + y * sin;
    double localY = y * cos - x * sin;
    return contains(rounded(localX), rounded(localY), point.r());
  }

  private double rounded(double value) {
    return Math.rint(value * 1e12) / 1e12;
  }

  private boolean contains(double x, double y, double r) {
    return circle(x, y, r) || square(x, y, r) || triangle(x, y, r);
  }

  private boolean circle(double x, double y, double r) {
    return x >= 0 && y >= 0 && y * y <= r * r / 4 - x * x;
  }

  private boolean square(double x, double y, double r) {
    return x >= -r && x <= 0 && y >= 0 && y <= r;
  }

  private boolean triangle(double x, double y, double r) {
    return x >= 0 && y >= x - r && y <= 0;
  }
}
