package dev.gearhub.search;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import dev.gearhub.catalog.CatalogService;
import dev.gearhub.common.*;
import jakarta.annotation.PreDestroy;
import java.io.StringReader;
import java.util.*;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class SearchService {
  private final Db db;
  private final TransactionTemplate tx;
  private final CatalogService catalog;
  private final ElasticsearchClient client;
  private final String index;
  private boolean ready;

  public SearchService(
      Db db,
      TransactionTemplate tx,
      CatalogService catalog,
      @Value("${gearhub.elastic-enabled}") boolean enabled,
      @Value("${gearhub.elastic-url}") String url,
      @Value("${gearhub.elastic-index}") String index) {
    this.db = db;
    this.tx = tx;
    this.catalog = catalog;
    this.index = index;
    this.client = enabled ? ElasticsearchClient.of(b -> b.host(url)) : null;
  }

  private synchronized void ensureIndex() throws Exception {
    if (ready || client == null) return;
    if (!client.indices().exists(e -> e.index(index)).value())
      client
          .indices()
          .create(
              c ->
                  c.index(index)
                      .withJson(
                          new StringReader(
                              """
            {"settings":{"analysis":{"analyzer":{"vi_folded":{"tokenizer":"standard","filter":["lowercase","asciifolding"]}}}},"mappings":{"properties":{
            "name":{"type":"text","analyzer":"vi_folded"},"description":{"type":"text","analyzer":"vi_folded"},"category":{"type":"keyword"},"brand":{"type":"keyword"},"active":{"type":"boolean"},"price":{"type":"long"},"created_at":{"type":"date"}}}}
            """)));
    ready = true;
  }

  @Scheduled(fixedDelay = 5000)
  public void drain() {
    if (client == null) return;
    try {
      ensureIndex();
      for (int i = 0; i < 20; i++) {
        Boolean processed =
            tx.execute(
                t -> {
                  var event =
                      db.find(
                          "select * from outbox where available_at<=now() order by id limit 1 for update skip locked");
                  if (event.isEmpty()) return false;
                  long eid = Db.number(event.get(), "id");
                  UUID pid = Db.id(event.get().get("product_id"));
                  try {
                    var product =
                        db.one(
                            "select p.*,(select min(price) from skus where product_id=p.id and active) price from products p where id=?",
                            pid);
                    client.index(r -> r.index(index).id(pid.toString()).document(product));
                    db.exec("delete from outbox where id=?", eid);
                  } catch (Exception ex) {
                    db.exec(
                        "update outbox set attempts=attempts+1,available_at=now()+ make_interval(secs=>least(300,5*power(2,least(attempts,6)))::int) where id=?",
                        eid);
                    LoggerFactory.getLogger(getClass())
                        .warn("Search event {} will retry: {}", eid, ex.getMessage());
                  }
                  return true;
                });
        if (!Boolean.TRUE.equals(processed)) break;
      }
    } catch (Exception e) {
      ready = false;
      LoggerFactory.getLogger(getClass())
          .warn("Search unavailable; PostgreSQL fallback remains available: {}", e.getMessage());
    }
  }

  public Map<String, Object> search(
      String q, String category, String brand, String sort, int page, int size) {
    page = Math.max(0, Math.min(page, 200));
    size = Math.max(1, Math.min(size, 48));
    if (client != null)
      try {
        ensureIndex();
        var filter = new ArrayList<Object>();
        filter.add(Map.of("term", Map.of("active", true)));
        if (!category.isBlank()) filter.add(Map.of("term", Map.of("category", category)));
        if (!brand.isBlank()) filter.add(Map.of("term", Map.of("brand", brand)));
        Object must =
            q.isBlank()
                ? Map.of("match_all", Map.of())
                : Map.of(
                    "multi_match",
                    Map.of(
                        "query",
                        q,
                        "operator", "and",
                        "fields",
                        List.of("name^3", "description"),
                        "fuzziness",
                        "AUTO:4,6"));
        var body = new LinkedHashMap<String, Object>();
        body.put("query", Map.of("bool", Map.of("must", must, "filter", filter)));
        body.put("from", page * size);
        body.put("size", size);
        body.put("track_total_hits", true);
        if (sort.equals("price-asc") || sort.equals("price-desc"))
          body.put("sort", List.of(Map.of("price", sort.endsWith("asc") ? "asc" : "desc")));
        else if (q.isBlank()) body.put("sort", List.of(Map.of("created_at", "desc")));
        var response =
            client.search(r -> r.index(index).withJson(new StringReader(db.json(body))), Map.class);
        var items = new ArrayList<Map<String, Object>>();
        for (var hit : response.hits().hits())
          db.find(
                  "select p.*,(select min(price) from skus where product_id=p.id and active) price,(select coalesce(sum(stock-reserved),0) from skus where product_id=p.id and active) available from products p where p.id=? and p.active",
                  UUID.fromString(hit.id()))
              .ifPresent(items::add);
        return Map.of(
            "items",
            items,
            "total",
            response.hits().total() == null ? items.size() : response.hits().total().value(),
            "page",
            page,
            "size",
            size,
            "engine",
            "elasticsearch");
      } catch (Exception e) {
        LoggerFactory.getLogger(getClass()).debug("Search fallback", e);
      }
    var result = new LinkedHashMap<>(catalog.list(q, category, brand, sort, page, size, false));
    result.put("engine", "postgresql");
    return result;
  }

  public void reindex() {
    db.exec("insert into outbox(product_id) select id from products");
  }

  @PreDestroy
  public void close() throws Exception {
    if (client != null) client.close();
  }
}
