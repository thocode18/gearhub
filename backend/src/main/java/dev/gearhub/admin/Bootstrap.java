package dev.gearhub.admin;

import dev.gearhub.auth.AuthService;
import dev.gearhub.common.Db;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class Bootstrap implements ApplicationRunner {
  private final Db db;
  private final PasswordEncoder passwords;
  private final String email, password;

  public Bootstrap(
      Db db,
      PasswordEncoder passwords,
      @Value("${gearhub.bootstrap-email}") String email,
      @Value("${gearhub.bootstrap-password}") String password) {
    this.db = db;
    this.passwords = passwords;
    this.email = email;
    this.password = password;
  }

  @Override
  public void run(ApplicationArguments args) {
    if (email.isBlank() || password.isBlank()) return;
    AuthService.passwordPolicy(password);
    db.exec(
        "insert into accounts(id,email,name,password_hash,role,verified) values(?,?,'Quản trị viên',?,'ADMIN',true) on conflict(email) do nothing",
        UUID.randomUUID(),
        email.trim().toLowerCase(Locale.ROOT),
        passwords.encode(password));
  }
}
