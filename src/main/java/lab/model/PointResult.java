package lab.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "point_result")
public class PointResult {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id")
  private Account owner;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "area_id")
  private AreaVersion area;

  private double x;

  private double y;

  private int r;

  private boolean hit;

  @Column(name = "checked_at")
  private Instant checkedAt;

  @Column(name = "elapsed_ns")
  private long elapsedNs;

  protected PointResult() {}

  public PointResult(Account owner, AreaVersion area, Point point, boolean hit, long elapsedNs) {
    this.owner = owner;
    this.area = area;
    x = point.x();
    y = point.y();
    r = point.r();
    this.hit = hit;
    this.elapsedNs = elapsedNs;
    checkedAt = Instant.now();
  }

  public Long getId() { return id; }
  public Account getOwner() { return owner; }
  public AreaVersion getArea() { return area; }
  public double getX() { return x; }
  public double getY() { return y; }
  public int getR() { return r; }
  public boolean isHit() { return hit; }
  public Instant getCheckedAt() { return checkedAt; }
  public long getElapsedNs() { return elapsedNs; }

}
