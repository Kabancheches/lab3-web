package lab.web;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.*;
import jakarta.inject.Inject;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.*;
import jakarta.websocket.Session;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lab.service.Checks.HistoryChanged;

@ApplicationScoped
public class SocketClients {
  private record Client(long user, String sessionId) {}
  private final Map<Session, Client> clients = new ConcurrentHashMap<>();

  public void add(Session socket, HttpSession http) throws IOException {
    clients.put(socket, new Client((Long) http.getAttribute("user"), http.getId()));
    send(socket, "ready");
  }

  public void remove(Session socket) { clients.remove(socket); }

  public void notifyUser(@Observes(during = TransactionPhase.AFTER_SUCCESS) HistoryChanged event) {
    for (var entry : clients.entrySet()) {
      if (entry.getValue().user() == event.user()) send(entry.getKey(), "history");
    }
  }

  private void send(Session socket, String message) {
    synchronized (socket) {
      try {
        if (socket.isOpen()) socket.getBasicRemote().sendText(message);
      } catch (IOException | IllegalStateException e) {
        disconnect(socket);
      }
    }
  }

  private void disconnect(Session socket) {
    remove(socket);
    try {
      socket.close();
    } catch (IOException ignored) {
      return;
    }
  }

  public void logout(String sessionId) {
    for (var entry : clients.entrySet()) {
      if (entry.getValue().sessionId().equals(sessionId)) disconnect(entry.getKey());
    }
  }

  @WebListener
  public static class Expiration implements HttpSessionListener {
    @Inject SocketClients clients;

    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
      clients.logout(event.getSession().getId());
    }
  }
}
