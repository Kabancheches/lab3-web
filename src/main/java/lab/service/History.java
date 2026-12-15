package lab.service;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.*;
import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import javax.sql.DataSource;
import java.io.*;
import java.sql.*;
import java.time.*;
import java.util.*;
import lab.model.PointResult;

@ApplicationScoped
public class History {
  public static final int PAGE_SIZE = 12;
  @PersistenceContext EntityManager em;
  @Resource(lookup = "java:/jdbc/Lab3DS") DataSource dataSource;

  public record Filter(Long area, Boolean hit, Instant from, Instant until, String sort) implements Serializable {}
  public record Page(List<PointResult> rows, int number, int pages) {}

  public Page page(long user, Filter filter, int number) {
    String where = " where p.owner.id = :user";
    Map<String, Object> values = new HashMap<>();
    values.put("user", user);
    if (filter.area() != null) {
      where += " and p.area.id = :area";
      values.put("area", filter.area());
    }
    if (filter.hit() != null) {
      where += " and p.hit = :hit";
      values.put("hit", filter.hit());
    }
    if (filter.from() != null) {
      where += " and p.checkedAt >= :start";
      values.put("start", filter.from());
    }
    if (filter.until() != null) {
      where += " and p.checkedAt <= :end";
      values.put("end", filter.until());
    }
    var count = em.createQuery("select count(p) from PointResult p" + where, Long.class);
    String order = " order by p.checkedAt desc, p.id desc";
    if ("old".equals(filter.sort())) order = " order by p.checkedAt, p.id";
    if ("radius".equals(filter.sort())) order = " order by p.r, p.id desc";
    var query = em.createQuery("select p from PointResult p join fetch p.area" + where + order, PointResult.class);
    for (var entry : values.entrySet()) {
      count.setParameter(entry.getKey(), entry.getValue());
      query.setParameter(entry.getKey(), entry.getValue());
    }
    int pages = Math.max(1, (int) Math.ceil(count.getSingleResult() / (double) PAGE_SIZE));
    int current = Math.clamp(number, 1, pages);
    List<PointResult> rows = query.setFirstResult((current - 1) * PAGE_SIZE).setMaxResults(PAGE_SIZE).getResultList();
    return new Page(rows, current, pages);
  }

  public String markers(long user, long area) {
    var points = em.createQuery("""
        select distinct p.x, p.y, p.r, p.hit from PointResult p
        where p.owner.id = :user and p.area.id = :area order by p.r desc
        """, Object[].class).setParameter("user", user).setParameter("area", area).getResultList();
    JsonArrayBuilder markers = Json.createArrayBuilder();
    for (Object[] point : points) {
      markers.add(Json.createArrayBuilder().add((Double) point[0]).add((Double) point[1])
          .add((Integer) point[2]).add((Boolean) point[3]));
    }
    return markers.build().toString();
  }

  @Transactional
  public void export(long user, Writer writer) throws IOException {
    String sql = """
        select id,x,y,r,hit,area_id,checked_at,elapsed_ns from point_result
        where user_id = ? order by id
        """;
    try (Connection db = dataSource.getConnection(); PreparedStatement query = db.prepareStatement(sql)) {
      query.setLong(1, user);
      query.setFetchSize(200);
      try (ResultSet rows = query.executeQuery()) {
        writer.write("id,x,y,r,hit,area,time_utc,elapsed_ns\r\n");
        while (rows.next()) {
          writer.write(rows.getLong(1) + "," + rows.getDouble(2) + "," + rows.getDouble(3) + ","
              + rows.getInt(4) + "," + rows.getBoolean(5) + "," + rows.getLong(6) + ","
              + rows.getTimestamp(7).toInstant() + "," + rows.getLong(8) + "\r\n");
        }
      }
    } catch (SQLException e) {
      throw new IllegalStateException("Ошибка чтения истории", e);
    }
  }
}
