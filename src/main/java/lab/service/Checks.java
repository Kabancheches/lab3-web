package lab.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.json.*;
import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import jakarta.validation.Validator;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import lab.model.*;

@ApplicationScoped
public class Checks {
  public record HistoryChanged(long user) {}

  public static class KeyConflict extends RuntimeException {
    public KeyConflict() {
      super("Этот ключ уже использован для другого запроса.");
    }
  }

  @PersistenceContext EntityManager em;
  @Inject Areas areas;
  @Inject Checker checker;
  @Inject Validator validator;
  @Inject Event<HistoryChanged> changes;

  @Transactional
  public String checkFile(long userId, Long areaId, String key, byte[] body) {
    String digest = digest(areaId, body);
    Account owner = em.find(Account.class, userId, LockModeType.PESSIMISTIC_WRITE);
    var saved = em.createQuery("select b from Receipt b where b.owner = :u and b.requestKey = :k", Receipt.class)
        .setParameter("u", owner).setParameter("k", key).getResultList();
    if (!saved.isEmpty()) {
      Receipt receipt = saved.getFirst();
      if (!receipt.getDigest().equals(digest)) throw new KeyConflict();
      return receipt.getResponse();
    }
    List<Point> points = PointFile.read(body);
    AreaVersion area = getArea(areaId);
    List<PointResult> results = new ArrayList<>();
    for (int i = 0; i < points.size(); i++) {
      results.add(save(owner, area, points.get(i), i + 1));
    }
    String result = toJson(results);
    em.persist(new Receipt(owner, key, digest, result));
    changes.fire(new HistoryChanged(userId));
    return result;
  }

  private String digest(Long area, byte[] body) {
    try {
      MessageDigest md = MessageDigest.getInstance("SHA-256");
      String version = (area == null ? "current" : area.toString()) + ".";
      md.update(version.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(md.digest(body));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException(e);
    }
  }

  @Transactional
  public boolean check(long userId, Long areaId, Point point) {
    Account owner = em.find(Account.class, userId);
    AreaVersion area = getArea(areaId);
    PointResult result = save(owner, area, point, 1);
    changes.fire(new HistoryChanged(userId));
    return result.isHit();
  }

  private AreaVersion getArea(Long areaId) {
    AreaVersion area = areas.get(areaId);
    if (area.isLegacy()) {
      throw new IllegalArgumentException("Архивная область доступна только для просмотра.");
    }
    return area;
  }

  private PointResult save(Account owner, AreaVersion area, Point point, int number) {
    var errors = validator.validate(point);
    if (!errors.isEmpty()) {
      var error = errors.iterator().next();
      throw new IllegalArgumentException("Точка №" + number + ": " + error.getMessage());
    }

    long start = System.nanoTime();
    boolean hit = checker.isHit(point, area);
    long elapsed = System.nanoTime() - start;

    PointResult result = new PointResult(owner, area, point, hit, elapsed);
    em.persist(result);
    return result;
  }

  private String toJson(List<PointResult> results) {
    JsonArrayBuilder rows = Json.createArrayBuilder();
    for (PointResult row : results) {
      rows.add(Json.createObjectBuilder()
          .add("id", row.getId()).add("x", row.getX()).add("y", row.getY()).add("r", row.getR())
          .add("hit", row.isHit()).add("area", row.getArea().getId())
          .add("time", row.getCheckedAt().toString()).add("elapsedNs", row.getElapsedNs()));
    }
    return Json.createObjectBuilder().add("results", rows).build().toString();
  }
}
