package dev.gearhub.notifications;

import dev.gearhub.auth.*;
import dev.gearhub.common.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {
  private final Db db;
  private final Tokens jwt;
  private final Map<SseEmitter, Connection> connections = new ConcurrentHashMap<>();

  private static class Connection {
    final Actor actor;
    final Instant expires;
    long last;

    Connection(Actor a, Instant e, long l) {
      actor = a;
      expires = e;
      last = l;
    }
  }

  public NotificationController(Db db, Tokens jwt) {
    this.db = db;
    this.jwt = jwt;
  }

  @GetMapping
  Object list() {
    return Map.of(
        "items",
        db.rows(
            "select * from notifications where account_id=? order by id desc limit 50",
            Actor.current().id()),
        "unread",
        Db.number(
            db.one(
                "select count(*) total from notifications where account_id=? and read_at is null",
                Actor.current().id()),
            "total"));
  }

  @PostMapping("/read")
  void read() {
    db.exec(
        "update notifications set read_at=now() where account_id=? and read_at is null",
        Actor.current().id());
  }

  @GetMapping(value = "/stream", produces = "text/event-stream")
  SseEmitter stream(
      @RequestHeader("Authorization") String auth,
      @RequestHeader(value = "Last-Event-ID", defaultValue = "0") long last) {
    Actor actor = Actor.current();
    if (connections.values().stream().filter(c -> c.actor.id().equals(actor.id())).count() >= 5)
      throw new Problem(429, "TOO_MANY_STREAMS", "Tối đa 5 kết nối realtime mỗi tài khoản.");
    var emitter = new SseEmitter(55000L);
    var connection =
        new Connection(actor, jwt.decode(auth.substring(7)).getExpiresAt(), Math.max(0, last));
    connections.put(emitter, connection);
    emitter.onCompletion(() -> connections.remove(emitter));
    emitter.onTimeout(
        () -> {
          connections.remove(emitter);
          emitter.complete();
        });
    emitter.onError(e -> connections.remove(emitter));
    return emitter;
  }

  @Scheduled(fixedDelay = 2000)
  void publish() {
    connections.forEach(
        (emitter, c) -> {
          try {
            if (c.expires.isBefore(Instant.now())
                || db.find(
                        "select s.id from sessions s join accounts a on a.id=s.account_id where s.id=? and not s.revoked and s.expires_at>now() and a.enabled and (not a.mfa_enabled or s.mfa_verified)",
                        c.actor.sessionId())
                    .isEmpty()) {
              emitter.complete();
              connections.remove(emitter);
              return;
            }
            for (var row :
                db.rows(
                    "select id,message,order_id,created_at from notifications where account_id=? and id>? order by id limit 100",
                    c.actor.id(),
                    c.last)) {
              long id = Db.number(row, "id");
              emitter.send(SseEmitter.event().id(Long.toString(id)).name("notification").data(row));
              c.last = id;
            }
            emitter.send(SseEmitter.event().comment("heartbeat"));
          } catch (Exception e) {
            connections.remove(emitter);
            emitter.complete();
          }
        });
  }
}
