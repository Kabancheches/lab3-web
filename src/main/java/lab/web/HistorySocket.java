package lab.web;

import jakarta.inject.Inject;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.*;
import jakarta.websocket.server.*;
import java.io.IOException;
import java.net.URI;
import java.util.List;

@ServerEndpoint(value = "/events", configurator = HistorySocket.Handshake.class)
public class HistorySocket {
  @Inject SocketClients clients;

  public static class Handshake extends ServerEndpointConfig.Configurator {
    @Override
    public void modifyHandshake(ServerEndpointConfig config, HandshakeRequest request, HandshakeResponse response) {
      HttpSession http = (HttpSession) request.getHttpSession();
      String origin = null;
      for (var entry : request.getHeaders().entrySet()) {
        List<String> values = entry.getValue();
        if ("Origin".equalsIgnoreCase(entry.getKey()) && values.size() == 1) origin = values.getFirst();
      }
      if (http != null && http.getAttribute("user") != null && AccessFilter.sameOrigin(origin, URI.create((String) http.getAttribute("loginUrl")))) {
        config.getUserProperties().put("httpSession", http);
      }
    }
  }

  @OnOpen
  public void open(Session socket, EndpointConfig config) throws IOException {
    HttpSession http = (HttpSession) config.getUserProperties().get("httpSession");
    if (http == null || http.getAttribute("user") == null) {
      socket.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Sign in"));
      return;
    }
    clients.add(socket, http);
  }

  @OnClose
  public void close(Session socket) { clients.remove(socket); }
}
