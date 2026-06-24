package com.example.client.service;

import com.example.client.domain.User;
import com.example.client.domain.UserApiClient;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

// WebClient による外部API呼び出し。
//
// WebClient は本来リアクティブ (ノンブロッキング) で、戻り値は Mono<T> / Flux<T>。
// 今回は MVC アプリ内で同期的に値が欲しいので、最後に .block() でブロッキングして値を取り出している。
//   - bodyToMono(T) … 単一オブジェクト
//   - bodyToFlux(T) … 要素のストリーム → collectList() で List<T> にまとめる
// .block() を呼ぶと結果が返るまでスレッドが待つ。リアクティブの旨味は消えるが、使い方の比較用。
@Service
public class WebClientUserService implements UserApiClient {

  private final WebClient webClient;

  // AppConfig で定義した mockWebClient Bean が注入される。
  public WebClientUserService(WebClient mockWebClient) {
    this.webClient = mockWebClient;
  }

  @Override
  public List<User> findAll() {
    return webClient
        .get()
        .uri("/api/users")
        .retrieve()
        .bodyToFlux(User.class)
        .collectList()
        .block();
  }

  @Override
  public User findById(Long id) {
    // uri テンプレートの {id} は可変長引数で展開され、URLエンコードも行われる。
    return webClient
        .get()
        .uri("/api/users/{id}", id)
        .retrieve()
        .bodyToMono(User.class)
        .block();
  }

  @Override
  public User create(User user) {
    return webClient
        .post()
        .uri("/api/users")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(user) // bodyValue: そのままオブジェクトをJSON本文にする
        .retrieve()
        .bodyToMono(User.class)
        .block();
  }
}
