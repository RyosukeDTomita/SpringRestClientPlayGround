package com.example.client.controller;

import com.example.client.controller.dto.CreateUserRequest;
import com.example.client.domain.User;
import com.example.client.domain.UserApiClient;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// 「コントローラ → HTTPクライアント → 外部API (Mock Server)」を体験するためのプロキシ。
//
// /proxy/webclient/** … WebClient 実装で外部APIを叩く
// /proxy/restclient/** … RestClient 実装で外部APIを叩く
// パスだけ違って中身は同じ操作なので、両クライアントの使い方の差を見比べられる。
@RestController
@RequestMapping("/proxy")
public class UserProxyController {

  private final UserApiClient webClientUserService;
  private final UserApiClient restClientUserService;

  // どちらも UserApiClient 型なので、Spring は「引数名 = Bean名」で解決する。
  // (webClientUserService → WebClientUserService, restClientUserService → RestClientUserService)
  public UserProxyController(
      UserApiClient webClientUserService, UserApiClient restClientUserService) {
    this.webClientUserService = webClientUserService;
    this.restClientUserService = restClientUserService;
  }

  // ---- WebClient ----
  @GetMapping("/webclient/users")
  public List<User> webClientFindAll() {
    return webClientUserService.findAll();
  }

  @GetMapping("/webclient/users/{id}")
  public User webClientFindById(@PathVariable Long id) {
    return webClientUserService.findById(id);
  }

  @PostMapping("/webclient/users")
  @ResponseStatus(HttpStatus.CREATED)
  public User webClientCreate(@Valid @RequestBody CreateUserRequest request) {
    return webClientUserService.create(new User(null, request.name(), request.email()));
  }

  // ---- RestClient ----
  @GetMapping("/restclient/users")
  public List<User> restClientFindAll() {
    return restClientUserService.findAll();
  }

  @GetMapping("/restclient/users/{id}")
  public User restClientFindById(@PathVariable Long id) {
    return restClientUserService.findById(id);
  }

  @PostMapping("/restclient/users")
  @ResponseStatus(HttpStatus.CREATED)
  public User restClientCreate(@Valid @RequestBody CreateUserRequest request) {
    return restClientUserService.create(new User(null, request.name(), request.email()));
  }
}
