package lab.web;

import jakarta.inject.Inject;
import jakarta.json.*;
import jakarta.servlet.http.*;
import java.io.*;
import lab.service.Checks;
import lab.service.Checks.KeyConflict;

public class AreaCheckServlet extends HttpServlet {
  private static final int MAX_BYTES = 256 * 1024;
  @Inject Checks checks;

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    res.setContentType("application/json;charset=UTF-8");
    String type = req.getContentType();
    if (type == null || !type.split(";", 2)[0].trim().equalsIgnoreCase("application/json")) {
      error(res, 415, "Ожидается application/json.");
      return;
    }
    String key = req.getHeader("Idempotency-Key");
    if (key == null || !key.matches("[A-Za-z0-9._-]{1,100}")) {
      error(res, 400, "Укажите Idempotency-Key из 1–100 букв, цифр или знаков ._-");
      return;
    }
    byte[] body = req.getInputStream().readNBytes(MAX_BYTES + 1);
    if (body.length > MAX_BYTES) {
      error(res, 413, "Файл больше 256 КиБ.");
      return;
    }
    try {
      String version = req.getParameter("version");
      Long area = version == null ? null : Long.valueOf(version);
      long user = (Long) req.getSession(false).getAttribute("user");
      res.getWriter().write(checks.checkFile(user, area, key, body));
    } catch (KeyConflict e) {
      error(res, 409, e.getMessage());
    } catch (JsonException | ArithmeticException e) {
      error(res, 400, "Проверьте JSON. X и R должны быть целыми числами.");
    } catch (IllegalArgumentException e) {
      error(res, 400, e.getMessage());
    } catch (RuntimeException e) {
      getServletContext().log("Не удалось сохранить результат проверки", e);
      error(res, 500, "Ошибка обработки запроса.");
    }
  }

  private void error(HttpServletResponse res, int status, String message) throws IOException {
    res.setStatus(status);
    res.getWriter().write(Json.createObjectBuilder().add("error", message).build().toString());
  }
}
