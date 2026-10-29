package dev.gearhub.common;

import java.sql.Timestamp;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/** Small JDBC adapter for explicit, auditable transactional SQL. Catalog reads also use JPA. */
@Component
public class Db {
  public final JdbcTemplate jdbc;
  private final JsonMapper json = JsonMapper.builder().build();

  public Db(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  public List<Map<String, Object>> rows(String sql, Object... args) {
    return jdbc.queryForList(sql, args).stream().map(this::clean).toList();
  }

  public Map<String, Object> one(String sql, Object... args) {
    var rows = rows(sql, args);
    if (rows.isEmpty()) throw new Problem(404, "NOT_FOUND", "Không tìm thấy dữ liệu.");
    return rows.getFirst();
  }

  public Optional<Map<String, Object>> find(String sql, Object... args) {
    return rows(sql, args).stream().findFirst();
  }

  public int exec(String sql, Object... args) {
    return jdbc.update(sql, args);
  }

  public String json(Object value) {
    return json.writeValueAsString(value);
  }

  @SuppressWarnings("unchecked")
  public Map<String, Object> object(String value) {
    return json.readValue(value, Map.class);
  }

  public static UUID id(Object value) {
    try {
      return UUID.fromString(value.toString());
    } catch (Exception e) {
      throw new Problem(400, "INVALID_ID", "Mã định danh không hợp lệ.");
    }
  }

  public static long number(Map<String, Object> row, String field) {
    return ((Number) row.get(field)).longValue();
  }

  private Map<String, Object> clean(Map<String, Object> input) {
    var output = new LinkedHashMap<String, Object>();
    input.forEach(
        (key, value) -> {
          if (value instanceof Timestamp time) value = time.toInstant().toString();
          else if (value instanceof UUID uuid) value = uuid.toString();
          else if (value != null
              && value.getClass().getName().equals("org.postgresql.util.PGobject"))
            value = json.readValue(value.toString(), Object.class);
          output.put(key, value);
        });
    return output;
  }
}
