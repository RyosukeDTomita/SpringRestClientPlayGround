package com.example.client.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;

// 2種類の HTTP クライアントを、同じ外部API (Mock Server) を指す baseUrl で構築する。
//
// どちらも `XxxClient.builder()` という静的ファクトリから明示的に組み立てている。
// baseUrl は application.yaml の `mock.base-url` から注入する。
//
// NOTE: Spring Boot は `WebClient.Builder` / `RestClient.Builder` を auto-config Beanとしても
//       提供しうる (観測性などの共通カスタマイズが乗る) が、Boot 4 では auto-config がモジュール
//       分割され、MVC(サーブレット)アプリでは WebClient.Builder が常には用意されない。
//       本プロジェクトでは挙動を分かりやすくするため、ビルダーを自前で生成している。
@Configuration
public class AppConfig {

  // WebClient: spring-webflux 由来。元々はリアクティブ (ノンブロッキング) クライアント。
  @Bean
  public WebClient mockWebClient(@Value("${mock.base-url}") String baseUrl) {
    return WebClient.builder().baseUrl(baseUrl).build();
  }

  // RestClient: Spring Framework 6.1+ で追加された「同期」クライアント。
  // WebClient と同じ流れるようなAPIを持ちつつ、戻り値が Mono/Flux ではなく素の値。
  @Bean
  public RestClient mockRestClient(@Value("${mock.base-url}") String baseUrl) {
    return RestClient.builder().baseUrl(baseUrl).build();
  }
}
