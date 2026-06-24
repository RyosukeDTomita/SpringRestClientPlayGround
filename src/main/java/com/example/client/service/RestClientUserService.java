package com.example.client.service;

import com.example.client.domain.User;
import com.example.client.domain.UserApiClient;
import java.util.List;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

// RestClient による外部API呼び出し。
//
// RestClient は Spring 6.1+ の「同期」HTTPクライアント。WebClient と同じ流れるようなAPIだが、
// 戻り値が Mono/Flux ではなく素の値なので .block() が不要で、コードが直線的になる。
//   - body(Class<T>) … 単一オブジェクト
//   - body(ParameterizedTypeReference<List<T>>) … ジェネリクス (List<T> など) はこちらで型を保持
@Service
public class RestClientUserService implements UserApiClient {

  private final RestClient restClient;

  // AppConfig で定義した mockRestClient Bean が注入される。
  public RestClientUserService(RestClient mockRestClient) {
    this.restClient = mockRestClient;
  }

  @Override
  public List<User> findAll() {
    return restClient
        .get()
        .uri("/api/users")
        .retrieve()
        .body(new ParameterizedTypeReference<List<User>>() {});
  }

  @Override
  public User findById(Long id) {
    return restClient.get().uri("/api/users/{id}", id).retrieve().body(User.class);
  }

  @Override
  public User create(User user) {
    return restClient
        .post()
        .uri("/api/users")
        .contentType(MediaType.APPLICATION_JSON)
        .body(user) // body: そのままオブジェクトをJSON本文にする
        .retrieve()
        .body(User.class);
  }
}
