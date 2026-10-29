package dev.gearhub.catalog;

import dev.gearhub.auth.Actor;
import dev.gearhub.common.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CatalogService {
  private final Db db;
  private final ProductRepository products;

  public CatalogService(Db db, ProductRepository products) {
    this.db = db;
    this.products = products;
  }

  public record SkuInput(
      UUID id,
      @NotBlank @Size(max = 80) String code,
      @NotBlank @Size(max = 150) String label,
      @Min(1) @Max(1000000000) long price,
      @Min(0) int stock,
      boolean active) {}

  public record ProductInput(
      @NotBlank @Pattern(regexp = "[a-z0-9]+(?:-[a-z0-9]+)*") @Size(max = 150) String slug,
      @NotBlank @Size(max = 200) String name,
      @Size(max = 10000) String description,
      @NotBlank @Size(max = 100) String category,
      @NotBlank @Size(max = 100) String brand,
      @Pattern(regexp = "^$|^/api/v1/uploads/[a-zA-Z0-9.\\-]+$") String imageUrl,
      boolean active,
      long version,
      @NotEmpty @Size(max = 50) List<@Valid SkuInput> skus) {}

  public Map<String, Object> list(
      String q, String category, String brand, String sort, int page, int size, boolean staff) {
    page = Math.max(0, page);
    size = Math.min(48, Math.max(1, size));
    String where =
        " where (? or p.active) and (?='' or p.name ilike ? or p.description ilike ?) and (?='' or p.category=?) and (?='' or p.brand=?)";
    String query = q == null ? "" : q.trim(),
        cat = category == null ? "" : category,
        b = brand == null ? "" : brand;
    var args =
        new ArrayList<Object>(
            Arrays.asList(staff, query, "%" + query + "%", "%" + query + "%", cat, cat, b, b));
    long total =
        Db.number(db.one("select count(*) total from products p" + where, args.toArray()), "total");
    String ordering =
        switch (sort == null ? "" : sort) {
          case "price-asc" -> "price asc nulls last";
          case "price-desc" -> "price desc nulls last";
          default -> "p.created_at desc,p.id";
        };
    args.add(size);
    args.add((long) page * size);
    var items =
        db.rows(
            "select p.*,(select min(price) from skus where product_id=p.id and active) price,(select coalesce(sum(stock-reserved),0) from skus where product_id=p.id and active) available from products p"
                + where
                + " order by "
                + ordering
                + " limit ? offset ?",
            args.toArray());
    return Map.of("items", items, "total", total, "page", page, "size", size);
  }

  public Map<String, Object> detail(String slug, boolean staff) {
    var entity =
        products
            .findBySlug(slug)
            .filter(p -> staff || p.active)
            .orElseThrow(() -> new Problem(404, "NOT_FOUND", "Không tìm thấy sản phẩm."));
    var product = new LinkedHashMap<String, Object>();
    product.put("id", entity.id);
    product.put("slug", entity.slug);
    product.put("name", entity.name);
    product.put("description", entity.description);
    product.put("category", entity.category);
    product.put("brand", entity.brand);
    product.put("image_url", entity.imageUrl);
    product.put("active", entity.active);
    product.put("version", entity.version);
    product.put("created_at", entity.createdAt);
    product.put(
        "skus",
        db.rows(
            "select id,code,label,price,stock,reserved,active,stock-reserved available from skus where product_id=? and (? or active) order by code",
            Db.id(product.get("id")),
            staff));
    return product;
  }

  @Transactional
  public Map<String, Object> save(UUID id, ProductInput in) {
    UUID pid = id == null ? UUID.randomUUID() : id;
    if (id == null)
      db.exec(
          "insert into products(id,slug,name,description,category,brand,image_url,active) values(?,?,?,?,?,?,?,?)",
          pid,
          in.slug(),
          in.name(),
          in.description(),
          in.category(),
          in.brand(),
          in.imageUrl(),
          in.active());
    else if (db.exec(
            "update products set slug=?,name=?,description=?,category=?,brand=?,image_url=?,active=?,version=version+1 where id=? and version=?",
            in.slug(),
            in.name(),
            in.description(),
            in.category(),
            in.brand(),
            in.imageUrl(),
            in.active(),
            pid,
            in.version())
        != 1)
      throw new Problem(409, "STALE_PRODUCT", "Sản phẩm đã thay đổi. Hãy tải lại trước khi sửa.");
    // Lock inventory in UUID order, matching checkout's order to avoid deadlocks.
    db.rows("select id from skus where product_id=? order by id for update", pid);
    var ids = new HashSet<UUID>();
    for (var sku : in.skus()) {
      UUID sid = sku.id() == null ? UUID.randomUUID() : sku.id();
      if (!ids.add(sid)) throw Problem.invalid("SKU bị lặp.");
      if (sku.id() == null)
        db.exec(
            "insert into skus(id,product_id,code,label,price,stock,active) values(?,?,?,?,?,?,?)",
            sid,
            pid,
            sku.code(),
            sku.label(),
            sku.price(),
            sku.stock(),
            sku.active());
      else if (db.exec(
              "update skus set code=?,label=?,price=?,stock=?,active=? where id=? and product_id=? and reserved<=?",
              sku.code(),
              sku.label(),
              sku.price(),
              sku.stock(),
              sku.active(),
              sid,
              pid,
              sku.stock())
          != 1)
        throw new Problem(
            409, "STOCK_CONFLICT", "SKU không hợp lệ hoặc tồn kho nhỏ hơn số đã giữ.");
    }
    // Omitted variants are deactivated, never deleted from order history.
    for (var sku : db.rows("select id from skus where product_id=?", pid))
      if (!ids.contains(Db.id(sku.get("id"))))
        db.exec("update skus set active=false where id=?", Db.id(sku.get("id")));
    db.exec("insert into outbox(product_id) values(?)", pid);
    audit("PRODUCT_SAVE", pid.toString());
    return detail(in.slug(), true);
  }

  public void audit(String action, String target) {
    db.exec(
        "insert into audit_log(actor_id,action,target) values(?,?,?)",
        Actor.current().id(),
        action,
        target);
  }
}
