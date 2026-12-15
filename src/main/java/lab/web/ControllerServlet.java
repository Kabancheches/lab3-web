package lab.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/api/*")
public class ControllerServlet extends HttpServlet {
  @Override
  protected void service(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
    String path = req.getPathInfo();
    String target;
    String method;
    if ("/check".equals(path)) {
      target = "check";
      method = "POST";
    } else if ("/history.csv".equals(path)) {
      target = "export";
      method = "GET";
    } else {
      res.sendError(404);
      return;
    }
    if (!method.equals(req.getMethod())) {
      res.setHeader("Allow", method);
      res.sendError(405);
      return;
    }
    getServletContext().getNamedDispatcher(target).forward(req, res);
  }
}
