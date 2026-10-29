package dev.gearhub.search;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class SearchController {
  private final SearchService search;

  public SearchController(SearchService search) {
    this.search = search;
  }

  @GetMapping("/search")
  Object search(
      @RequestParam(defaultValue = "") String q,
      @RequestParam(defaultValue = "") String category,
      @RequestParam(defaultValue = "") String brand,
      @RequestParam(defaultValue = "relevance") String sort,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "12") int size) {
    return search.search(q, category, brand, sort, page, size);
  }

  @PostMapping("/staff/search/reindex")
  void reindex() {
    search.reindex();
  }
}
