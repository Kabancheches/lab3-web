package lab.model;

import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class Transform {
  protected double dx;
  protected double dy;
  protected double angle;

  public double getDx() { return dx; }
  public double getDy() { return dy; }
  public double getAngle() { return angle; }
}
