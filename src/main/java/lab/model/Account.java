package lab.model;

import jakarta.persistence.*;

@Entity
@Table(name = "app_user")
public class Account {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String login;

  @Column(name = "password_hash")
  private String passwordHash;

  private boolean admin;

  protected Account() {}

  public Account(String login, String passwordHash) {
    this.login = login;
    this.passwordHash = passwordHash;
  }

  public Long getId() { return id; }
  public String getLogin() { return login; }
  public String getPasswordHash() { return passwordHash; }
  public boolean isAdmin() { return admin; }

}
