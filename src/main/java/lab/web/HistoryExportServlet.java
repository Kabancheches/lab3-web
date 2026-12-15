package lab.web;

import jakarta.inject.Inject;
import jakarta.servlet.http.*;
import java.io.IOException;
import lab.service.History;

public class HistoryExportServlet extends HttpServlet {
  @Inject History history;

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
    res.setContentType("text/csv;charset=UTF-8");
    res.setHeader("Content-Disposition", "attachment; filename=history.csv");
    history.export((Long) req.getSession(false).getAttribute("user"), res.getWriter());
  }
}
