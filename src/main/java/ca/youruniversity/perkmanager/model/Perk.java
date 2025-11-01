package ca.youruniversity.perkmanager.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Perk {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    @Column(length = 1000)
    private String description;
    private LocalDate expiryDate;
    private String region;
    private Integer voteScore = 0;
    @ManyToOne
    private Membership membership;
    @ManyToOne
    private Product product;
    public Perk() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public Integer getVoteScore() { return voteScore; }
    public void setVoteScore(Integer voteScore) { this.voteScore = voteScore; }
    public Membership getMembership() { return membership; }
    public void setMembership(Membership membership) { this.membership = membership; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
}
