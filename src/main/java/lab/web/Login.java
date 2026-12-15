package lab.web;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.*;
import jakarta.servlet.http.*;
import java.util.UUID;
import lab.model.Account;
import lab.service.Accounts;

@Named @RequestScoped
public class Login {
  @Inject Accounts accounts;
  @Inject HttpServletRequest request;
  private String name;
  private String password;

  public String enter() {
    Account account = accounts.login(name, password);
    if (account == null) {
      message("Неверный логин или пароль.");
      return null;
    }
    request.getSession().invalidate();
    HttpSession session = request.getSession(true);
    session.setAttribute("user", account.getId());
    session.setAttribute("login", account.getLogin());
    session.setAttribute("loginUrl", request.getRequestURL().toString());
    session.setAttribute("csrf", UUID.randomUUID().toString());
    return "/main.xhtml?faces-redirect=true";
  }

  public void register() {
    try {
      accounts.register(name, password);
      message("Пользователь создан. Введите пароль ещё раз и нажмите «Войти».");
    } catch (IllegalArgumentException e) {
      message(e.getMessage());
    }
  }

  public String leave() {
    request.getSession().invalidate();
    return "/login.xhtml?faces-redirect=true";
  }

  public static void message(String text) {
    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(text));
  }

  public long user() { return (Long) request.getSession(false).getAttribute("user"); }
  public boolean isAdmin() { return accounts.isAdmin(user()); }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getPassword() { return password; }
  public void setPassword(String password) { this.password = password; }
}
