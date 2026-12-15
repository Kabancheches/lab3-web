package lab.model;

import jakarta.persistence.*;

@Entity
@Table(name = "area_draft")
public class AreaDraft extends Transform {
  @Id
  private Long id;

  @Version
  private long revision;

  protected AreaDraft() {}

  public Long getId() { return id; }
  public long getRevision() { return revision; }
  public void change(double dx, double dy, double angle) {
    this.dx = dx;
    this.dy = dy;
    this.angle = angle;
  }
}
