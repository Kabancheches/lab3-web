package lab.web;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.*;
import java.util.List;
import lab.model.*;
import lab.service.*;

@Named @RequestScoped
public class PageData {
  @Inject History history;
  @Inject Areas areas;
  @Inject PointView view;
  @Inject Login login;
  private History.Page page;
  private int requestedPage;
  private History.Filter filter;
  private AreaVersion area;
  private List<AreaVersion> versions;

  public List<AreaVersion> getVersions() {
    if (versions == null) versions = areas.versions();
    return versions;
  }

  public AreaVersion getArea() {
    if (area == null || !area.getId().equals(view.getAreaId())) {
      area = areas.get(view.getAreaId());
    }
    return area;
  }

  public String getMarkers() { return history.markers(login.user(), view.getAreaId()); }
  public List<PointResult> getRows() { return page().rows(); }
  public int getPageNumber() { return page().number(); }
  public int getPageCount() { return page().pages(); }

  private History.Page page() {
    if (page == null || requestedPage != view.getPage() || !view.getFilter().equals(filter)) {
      requestedPage = view.getPage();
      filter = view.getFilter();
      page = history.page(login.user(), filter, requestedPage);
    }
    return page;
  }
}
