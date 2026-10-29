package dev.gearhub.catalog;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "products")
public class Product {
  @Id public UUID id;
  public String slug, name, description, category, brand, imageUrl;
  public boolean active;
  @Version public long version;
  public Instant createdAt;

  protected Product() {}
}
