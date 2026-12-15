package lab.web;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.*;
import jakarta.persistence.OptimisticLockException;
import java.io.Serializable;
import lab.model.AreaDraft;
import lab.service.Areas;

@Named @ViewScoped
public class AdminView implements Serializable {
  @Inject Areas areas;
  @Inject Login login;
  private long revision;
  private double dx, dy, angle;

  @PostConstruct
  public void load() {
    AreaDraft draft = areas.draft();
    revision = draft.getRevision();
    dx = draft.getDx();
    dy = draft.getDy();
    angle = draft.getAngle();
  }

  public void save(boolean publish) {
    try {
      areas.save(login.user(), revision, dx, dy, angle, publish);
      load();
      Login.message(publish ? "Версия опубликована." : "Черновик сохранён.");
    } catch (IllegalArgumentException e) {
      Login.message(e.getMessage());
    } catch (RuntimeException e) {
      for (Throwable cause = e; cause != null; cause = cause.getCause()) {
        if (cause instanceof OptimisticLockException) {
          Login.message("Черновик изменён в другой вкладке. Ваш ввод сохранён на экране. Загрузите свежий черновик перед повтором.");
          return;
        }
      }
      throw e;
    }
  }

  public long getRevision() { return revision; }
  public double getDx() { return dx; }
  public void setDx(double dx) { this.dx = dx; }
  public double getDy() { return dy; }
  public void setDy(double dy) { this.dy = dy; }
  public double getAngle() { return angle; }
  public void setAngle(double angle) { this.angle = angle; }
}
