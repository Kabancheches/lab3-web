package lab.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import java.security.*;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import lab.model.Account;

@ApplicationScoped
public class Accounts {
  private static final int ITERATIONS = 600_000;
  private static final SecureRandom RANDOM = new SecureRandom();

  @PersistenceContext EntityManager em;

  public Account login(String login, String password) {
    var users = em.createQuery("select u from Account u where u.login = :login", Account.class)
        .setParameter("login", login).getResultList();
    if (users.isEmpty() || password == null || password.length() > 128) return null;
    Account account = users.getFirst();
    String[] parts = account.getPasswordHash().split(":");
    byte[] salt = Base64.getDecoder().decode(parts[1]);
    byte[] expected = Base64.getDecoder().decode(parts[2]);
    byte[] actual = hash(password, salt, Integer.parseInt(parts[0]));
    return MessageDigest.isEqual(actual, expected) ? account : null;
  }

  @Transactional
  public void register(String login, String password) {
    if (login == null || !login.matches("[A-Za-z0-9_]{3,40}")) {
      throw new IllegalArgumentException("Логин должен содержать 3–40 латинских букв, цифр или знаков подчёркивания.");
    }
    if (password == null || password.length() < 12 || password.length() > 128) {
      throw new IllegalArgumentException("Длина пароля должна быть от 12 до 128 символов.");
    }
    byte[] salt = new byte[16];
    RANDOM.nextBytes(salt);
    var encoder = Base64.getEncoder();
    String encoded = ITERATIONS + ":" + encoder.encodeToString(salt) + ":"
        + encoder.encodeToString(hash(password, salt, ITERATIONS));
    int inserted = em.createNativeQuery("""
        insert into app_user(login, password_hash) values (?1, ?2)
        on conflict (login) do nothing
        """).setParameter(1, login).setParameter(2, encoded).executeUpdate();
    if (inserted == 0) throw new IllegalArgumentException("Этот логин уже занят.");
  }

  public boolean isAdmin(long id) {
    Account user = em.find(Account.class, id);
    return user != null && user.isAdmin();
  }

  private byte[] hash(String password, byte[] salt, int iterations) {
    var spec = new PBEKeySpec(password.toCharArray(), salt, iterations, 256);
    try {
      return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException(e);
    } finally {
      spec.clearPassword();
    }
  }
}
