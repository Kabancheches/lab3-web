package lab.service;

import jakarta.json.*;
import jakarta.json.stream.JsonParser;
import java.io.ByteArrayInputStream;
import java.util.*;
import lab.model.Point;

class PointFile {
  static List<Point> read(byte[] body) {
    try (JsonParser parser = Json.createParser(new ByteArrayInputStream(body))) {
      if (!parser.hasNext()) throw new IllegalArgumentException("Файл пуст.");
      parser.next();
      JsonValue root = parser.getValue();
      if (parser.hasNext()) throw new IllegalArgumentException("В файле должен быть один JSON-документ.");
      List<Point> points = new ArrayList<>();
      if (root instanceof JsonArray array) {
        if (array.isEmpty() || array.size() > 500) {
          throw new IllegalArgumentException("Требуется от 1 до 500 точек.");
        }
        for (JsonValue item : array) points.add(point(item));
      } else {
        points.add(point(root));
      }
      return points;
    }
  }

  private static Point point(JsonValue value) {
    if (!(value instanceof JsonObject obj)) throw new IllegalArgumentException("Ожидается объект точки.");
    int x = number(obj, "x").intValueExact();
    double y = number(obj, "y").doubleValue();
    int r = number(obj, "r").intValueExact();
    return new Point(x, y, r);
  }

  private static JsonNumber number(JsonObject point, String name) {
    if (!(point.get(name) instanceof JsonNumber number)) throw new IllegalArgumentException("Поле " + name + " должно быть числом.");
    return number;
  }
}
