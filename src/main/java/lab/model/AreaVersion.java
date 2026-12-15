package lab.model;

import jakarta.persistence.*;

@Entity
@Table(name = "area_version")
public class AreaVersion extends Transform {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private boolean legacy;

  public boolean isLegacy() { return legacy; }

  protected AreaVersion() {}

  public AreaVersion(AreaDraft draft) {
    dx = draft.getDx();
    dy = draft.getDy();
    angle = draft.getAngle();
  }

  public Long getId() { return id; }

}
