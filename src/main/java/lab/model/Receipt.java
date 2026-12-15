package lab.model;

import jakarta.persistence.*;

@Entity
@Table(name = "api_receipt")
public class Receipt {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id")
  private Account owner;

  @Column(name = "request_key")
  private String requestKey;

  private String digest;

  @Column(columnDefinition = "text")
  private String response;

  protected Receipt() {}

  public Receipt(Account owner, String requestKey, String digest, String response) {
    this.owner = owner;
    this.requestKey = requestKey;
    this.digest = digest;
    this.response = response;
  }

  public Long getId() { return id; }
  public Account getOwner() { return owner; }
  public String getRequestKey() { return requestKey; }
  public String getDigest() { return digest; }
  public String getResponse() { return response; }

}
