package dev.gearhub.catalog;

import dev.gearhub.common.*;
import jakarta.validation.Valid;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1")
public class CatalogController {
  private final CatalogService catalog;
  private final Db db;
  private final Path uploads;

  public CatalogController(
      CatalogService catalog, Db db, @Value("${gearhub.upload-dir}") String uploads) {
    this.catalog = catalog;
    this.db = db;
    this.uploads = Path.of(uploads).toAbsolutePath().normalize();
  }

  @GetMapping("/products")
  Object products(
      @RequestParam(defaultValue = "") String q,
      @RequestParam(defaultValue = "") String category,
      @RequestParam(defaultValue = "") String brand,
      @RequestParam(defaultValue = "newest") String sort,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "12") int size) {
    return catalog.list(q, category, brand, sort, page, size, false);
  }

  @GetMapping("/products/facets")
  Object facets() {
    return Map.of(
        "categories",
        db.rows("select distinct category name from products where active order by category"),
        "brands",
        db.rows("select distinct brand name from products where active order by brand"));
  }

  @GetMapping("/products/{slug}")
  Object detail(@PathVariable String slug) {
    return catalog.detail(slug, false);
  }

  @GetMapping("/staff/products")
  Object staffProducts(
      @RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "0") int page) {
    return catalog.list(q, "", "", "newest", page, 48, true);
  }

  @GetMapping("/staff/products/{slug}")
  Object staffDetail(@PathVariable String slug) {
    return catalog.detail(slug, true);
  }

  @PostMapping("/staff/products")
  Object create(@Valid @RequestBody CatalogService.ProductInput input) {
    return catalog.save(null, input);
  }

  @PutMapping("/staff/products/{id}")
  Object update(@PathVariable UUID id, @Valid @RequestBody CatalogService.ProductInput input) {
    return catalog.save(id, input);
  }

  @PostMapping("/staff/uploads")
  Object upload(@RequestParam MultipartFile file) throws IOException {
    if (file.isEmpty() || file.getSize() > 5 * 1024 * 1024)
      throw Problem.invalid("Ảnh phải từ 1 byte đến 5 MB.");
    byte[] data = file.getBytes();
    String ext;
    if (data.length > 8 && data[0] == (byte) 137 && data[1] == 80 && data[2] == 78 && data[3] == 71)
      ext = "png";
    else if (data.length > 3
        && data[0] == (byte) 255
        && data[1] == (byte) 216
        && data[2] == (byte) 255) ext = "jpg";
    else throw Problem.invalid("Chỉ chấp nhận PNG hoặc JPEG.");
    try (var stream = new java.io.ByteArrayInputStream(data);
        var input = javax.imageio.ImageIO.createImageInputStream(stream)) {
      var readers = javax.imageio.ImageIO.getImageReaders(input);
      if (!readers.hasNext()) throw Problem.invalid("Ảnh bị lỗi.");
      var reader = readers.next();
      try {
        reader.setInput(input);
        if ((long) reader.getWidth(0) * reader.getHeight(0) > 25000000)
          throw Problem.invalid("Ảnh tối đa 25 megapixel.");
      } finally {
        reader.dispose();
      }
    }
    Files.createDirectories(uploads);
    String name = UUID.randomUUID() + "." + ext;
    Files.write(uploads.resolve(name), data, StandardOpenOption.CREATE_NEW);
    return Map.of("url", "/api/v1/uploads/" + name);
  }

  @GetMapping("/uploads/{name}")
  ResponseEntity<?> image(@PathVariable String name) {
    if (!name.matches("[a-f0-9-]{36}\\.(png|jpg)"))
      throw new Problem(404, "NOT_FOUND", "Không tìm thấy ảnh.");
    Path path = uploads.resolve(name);
    if (!Files.isRegularFile(path)) throw new Problem(404, "NOT_FOUND", "Không tìm thấy ảnh.");
    return ResponseEntity.ok()
        .contentType(name.endsWith("png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG)
        .header("X-Content-Type-Options", "nosniff")
        .body(new FileSystemResource(path));
  }
}
