package dev.gearhub.commerce;

import dev.gearhub.auth.Actor;
import dev.gearhub.common.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class CartController {
  private final Db db;

  public CartController(Db db) {
    this.db = db;
  }

  public record Quantity(@Min(1) @Max(99) int quantity) {}

  public record Address(
      @NotBlank @Size(max = 100) String recipient,
      @Pattern(regexp = "[+0-9 ()-]{8,20}") String phone,
      @NotBlank @Size(max = 500) String line) {}

  @GetMapping("/cart")
  Object cart() {
    return db.rows(
        "select c.sku_id,c.quantity,s.label,s.code,s.price,s.stock-s.reserved available,p.name,p.slug,p.image_url,(s.active and p.active) active from cart_items c join skus s on s.id=c.sku_id join products p on p.id=s.product_id where c.account_id=? order by p.name",
        Actor.current().id());
  }

  @PutMapping("/cart/{sku}")
  void put(@PathVariable UUID sku, @Valid @RequestBody Quantity input) {
    db.one(
        "select s.id from skus s join products p on p.id=s.product_id where s.id=? and s.active and p.active",
        sku);
    db.exec(
        "insert into cart_items(account_id,sku_id,quantity) values(?,?,?) on conflict(account_id,sku_id) do update set quantity=excluded.quantity",
        Actor.current().id(),
        sku,
        input.quantity());
  }

  @DeleteMapping("/cart/{sku}")
  void remove(@PathVariable UUID sku) {
    db.exec("delete from cart_items where account_id=? and sku_id=?", Actor.current().id(), sku);
  }

  @GetMapping("/addresses")
  Object addresses() {
    return db.rows(
        "select id,recipient,phone,line from addresses where account_id=?", Actor.current().id());
  }

  @PostMapping("/addresses")
  Object addAddress(@Valid @RequestBody Address input) {
    UUID id = UUID.randomUUID();
    db.exec(
        "insert into addresses(id,account_id,recipient,phone,line) values(?,?,?,?,?)",
        id,
        Actor.current().id(),
        input.recipient(),
        input.phone(),
        input.line());
    return Map.of("id", id);
  }

  @DeleteMapping("/addresses/{id}")
  void deleteAddress(@PathVariable UUID id) {
    db.exec("delete from addresses where id=? and account_id=?", id, Actor.current().id());
  }
}
