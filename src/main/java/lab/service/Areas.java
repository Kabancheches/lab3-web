package lab.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import java.util.List;
import lab.model.*;

@ApplicationScoped
public class Areas {
  @PersistenceContext EntityManager em;

  public AreaDraft draft() { return em.find(AreaDraft.class, 1L); }

  public List<AreaVersion> versions() {
    return em.createQuery("select a from AreaVersion a order by a.id desc", AreaVersion.class).getResultList();
  }

  public AreaVersion get(Long id) {
    if (id == null) {
      return em.createQuery("select a from AreaVersion a order by a.id desc", AreaVersion.class)
          .setMaxResults(1).getSingleResult();
    }
    AreaVersion area = em.find(AreaVersion.class, id);
    if (area == null) throw new IllegalArgumentException("Версия области не найдена.");
    return area;
  }

  @Transactional
  public void save(long user, long revision, double dx, double dy, double angle, boolean publish) {
    if (!em.find(Account.class, user).isAdmin()) throw new SecurityException();
    if (!Double.isFinite(dx) || !Double.isFinite(dy) || !Double.isFinite(angle)
        || Math.abs(dx) > 10 || Math.abs(dy) > 10 || Math.abs(angle) > 360) {
      throw new IllegalArgumentException("Смещение должно быть от −10 до 10, угол от −360° до 360°.");
    }
    AreaDraft draft = em.find(AreaDraft.class, 1L, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
    if (draft.getRevision() != revision) throw new OptimisticLockException();
    draft.change(dx, dy, angle);
    if (publish) em.persist(new AreaVersion(draft));
    em.flush();
  }
}
