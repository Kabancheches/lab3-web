package lab.web;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.*;
import jakarta.servlet.http.HttpServletRequest;
import java.io.Serializable;
import java.time.*;
import java.util.*;
import lab.model.*;
import lab.service.*;

@Named @ViewScoped
public class PointView implements Serializable {
  private static final List<Integer> X_VALUES = List.of(-3, -2, -1, 0, 1, 2, 3, 4, 5);
  private static final List<Integer> RADII = List.of(1, 2, 3, 4, 5);
  @Inject Areas areas;
  @Inject Checks checks;
  @Inject Login login;
  @Inject HttpServletRequest request;
  private Integer x;
  private String y;
  private Integer r;
  private Long areaId, filterArea;
  private String hit = "", from = "", until = "", sort = "new";
  private History.Filter filter = new History.Filter(null, null, null, null, "new");
  private int page = 1;

  @PostConstruct
  public void init() {
    String version = request.getParameter("v");
    try {
      areaId = areas.get(version == null ? null : Long.valueOf(version)).getId();
    } catch (IllegalArgumentException e) {
      areaId = areas.get(null).getId();
      Login.message("Версия не найдена. Открыта текущая область.");
    }
    String radius = request.getParameter("r");
    if (radius != null && radius.matches("[1-5]")) r = Integer.valueOf(radius);
  }

  public void submit() {
    try {
      double value = Double.parseDouble(y.trim().replace(',', '.'));
      Point point = new Point(x, value, r);
      boolean hit = checks.check(login.user(), areaId, point);
      page = 1;
      Login.message(hit ? "Попадание" : "Промах");
    } catch (IllegalArgumentException e) {
      Login.message(e.getMessage());
    }
  }

  public void apply() {
    try {
      Instant start = instant(from);
      Instant end = instant(until);
      if (start != null && end != null && start.isAfter(end)) {
        Login.message("Начало периода должно предшествовать концу.");
        return;
      }
      Boolean result = hit == null || hit.isEmpty() ? null : Boolean.valueOf(hit);
      filter = new History.Filter(filterArea, result, start, end, sort);
      page = 1;
    } catch (DateTimeException e) {
      Login.message("Введите дату и время в формате ГГГГ-ММ-ДДTчч:мм (UTC).");
    }
  }

  private Instant instant(String value) {
    return value == null || value.isBlank() ? null : LocalDateTime.parse(value).toInstant(ZoneOffset.UTC);
  }

  public void turn(int delta) { page = Math.max(1, page + delta); }
  public List<Integer> getXValues() { return X_VALUES; }
  public List<Integer> getRadiusValues() { return RADII; }
  public Integer getX() { return x; }
  public void setX(Integer x) { this.x = x; }
  public String getY() { return y; }
  public void setY(String y) { this.y = y; }
  public Integer getR() { return r; }
  public void setR(Integer r) { this.r = r; }
  public Long getAreaId() { return areaId; }
  public void setAreaId(Long areaId) { this.areaId = areaId; }
  public Long getFilterArea() { return filterArea; }
  public void setFilterArea(Long filterArea) { this.filterArea = filterArea; }
  public String getHit() { return hit; }
  public void setHit(String hit) { this.hit = hit; }
  public String getFrom() { return from; }
  public void setFrom(String from) { this.from = from; }
  public String getUntil() { return until; }
  public void setUntil(String until) { this.until = until; }
  public String getSort() { return sort; }
  public void setSort(String sort) { this.sort = sort; }
  public int getPage() { return page; }
  public History.Filter getFilter() { return filter; }
}
