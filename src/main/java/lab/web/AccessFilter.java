package lab.web;

import jakarta.inject.Inject;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URI;
import lab.service.Accounts;

@WebFilter("/*")
public class AccessFilter extends HttpFilter {
  @Inject Accounts accounts;

  @Override
  protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws IOException, ServletException {
    String path = req.getServletPath();
    if (path.startsWith("/jakarta.faces.resource/")) {
      chain.doFilter(req, res);
      return;
    }
    res.setHeader("Cache-Control", "no-store");
    HttpSession session = req.getSession(false);
    Long user = session == null ? null : (Long) session.getAttribute("user");
    boolean api = "/api".equals(path);
    if (user == null && !"/login.xhtml".equals(path)) {
      if (api || req.getRequestURI().endsWith("/events")) res.sendError(401);
      else res.sendRedirect(req.getContextPath() + "/login.xhtml");
      return;
    }
    if ("/admin.xhtml".equals(path) && !accounts.isAdmin(user)) {
      res.sendError(403);
      return;
    }
    if ("POST".equals(req.getMethod())) {
      if (api) {
        String token = req.getHeader("X-CSRF-Token");
        if (token == null || !token.equals(session.getAttribute("csrf"))) {
          res.sendError(403);
          return;
        }
      } else {
        String origin = req.getHeader("Origin");
        if (origin == null) origin = req.getHeader("Referer");
        if (!sameOrigin(origin, URI.create(req.getRequestURL().toString()))) {
          res.sendError(403);
          return;
        }
      }
    }
    chain.doFilter(req, res);
  }

  static boolean sameOrigin(String origin, URI target) {
    if (origin == null) return false;
    try {
      URI source = URI.create(origin);
      boolean secure = "https".equals(target.getScheme()) || "wss".equals(target.getScheme());
      String scheme = secure ? "https" : "http";
      int defaultPort = secure ? 443 : 80;
      return scheme.equals(source.getScheme()) && target.getHost().equalsIgnoreCase(source.getHost())
          && (source.getPort() < 0 ? defaultPort : source.getPort())
          == (target.getPort() < 0 ? defaultPort : target.getPort());
    } catch (IllegalArgumentException e) {
      return false;
    }
  }
}
