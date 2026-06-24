# spring-http-client-study

Spring Boot 4 で **WebClient** と **RestClient** を、コントローラ経由で外部API (Mock Server) に投げて
「基本的な使い方」と「両者の違い」を学ぶための学習用プロジェクト。

```
ブラウザ/curl ──▶ UserProxyController ──┬─▶ WebClientUserService  ──▶ WebClient  ──┐
                  (Spring MVC / 8080)    └─▶ RestClientUserService ──▶ RestClient ──┴─▶ Mock Server
                                                                                       (WireMock / 1080)
```

`/proxy/webclient/**` と `/proxy/restclient/**` は同じ操作をするが、内部で使うクライアントだけが違う。
2つを叩き比べることで、クライアントの使い方の差が分かる。

---

## ディレクトリ構成

```
src/main/java/com/example/client/
├── ClientApplication.java          # エントリポイント
├── config/AppConfig.java           # WebClient / RestClient のBean定義 (baseUrl 固定)
├── controller/
│   ├── UserProxyController.java     # /proxy/webclient/**, /proxy/restclient/**
│   └── dto/CreateUserRequest.java   # POST のリクエストボディ (+ バリデーション)
├── domain/
│   ├── User.java                    # 外部APIのユーザー表現 (record)
│   └── UserApiClient.java           # 外部API呼び出しのポート (両実装が実装)
└── service/
    ├── WebClientUserService.java    # WebClient 実装
    └── RestClientUserService.java   # RestClient 実装

mock/mappings/                       # WireMock のスタブ定義 (外部APIの振る舞い)
```

---

## エンドポイント

| メソッド | パス | 説明 |
| --- | --- | --- |
| GET | `/proxy/webclient/users` | WebClient で一覧取得 |
| GET | `/proxy/webclient/users/{id}` | WebClient で1件取得 |
| POST | `/proxy/webclient/users` | WebClient で作成 |
| GET | `/proxy/restclient/users` | RestClient で一覧取得 |
| GET | `/proxy/restclient/users/{id}` | RestClient で1件取得 |
| POST | `/proxy/restclient/users` | RestClient で作成 |

Mock Server (WireMock) 側のスタブ:

- `GET /api/users` → Alice, Bob の2件
- `GET /api/users/1`, `/api/users/2` → 各1件
- `GET /api/users/999` → 404 (エラー時の挙動確認用)
- `POST /api/users` → 201 (送った name/email をそのまま echo)

---

## 起動方法

### 前提

`SpringBootStudy` と同じく Nix flake + direnv + podman + gradle (wrapper なし) を使う。

```bash
direnv allow      # または: nix develop
```

### 一括起動 (アプリをコンテナで動かす)

```bash
./deploy.sh       # WireMock 起動 → gradle bootJar → nix でコンテナ化 → 起動
./stop.sh         # アプリと WireMock を停止
```

### ローカル開発 (gradle bootRun)

```bash
./deploy.sh --mock-only   # WireMock だけ起動
gradle bootRun            # アプリをローカル起動
```

### 動作確認

```bash
curl localhost:8080/proxy/webclient/users        | jq
curl localhost:8080/proxy/restclient/users/1     | jq
curl -X POST localhost:8080/proxy/restclient/users \
  -H 'Content-Type: application/json' \
  -d '{"name":"Carol","email":"carol@example.com"}' | jq
```

---

## WebClient と RestClient の違い

どちらも「流れるようなAPI (fluent API)」で書ける同じ系統のクライアントだが、性格が違う。

| | WebClient | RestClient |
| --- | --- | --- |
| 由来 | spring-webflux (リアクティブ) | spring-web (Spring 6.1+) |
| 同期/非同期 | 本来は**非同期** (ノンブロッキング) | **同期** (ブロッキング) |
| 戻り値 | `Mono<T>` / `Flux<T>` | 素の `T` / `List<T>` |
| 値の取り出し | `.bodyToMono(T).block()` など | `.body(T)` (そのまま) |
| 必要な依存 | `spring-boot-starter-webflux` | `spring-boot-starter-web` に同梱 |
| 向いている場面 | 非同期・ストリーミング・大量並行I/O | 普通の同期的なREST呼び出し |

コードの差 (1件取得):

```java
// WebClient: Mono が返るので .block() で値にする
User u = webClient.get().uri("/api/users/{id}", id)
        .retrieve().bodyToMono(User.class).block();

// RestClient: 最初から素の値が返る
User u = restClient.get().uri("/api/users/{id}", id)
        .retrieve().body(User.class);
```

ポイント:

- **同期処理しか要らないなら RestClient** が素直。`.block()` が要らず、スタックトレースも追いやすい。
  Spring としても、同期用途では `RestTemplate` の後継として RestClient を推奨している。
- **非同期・ノンブロッキングが必要なら WebClient**。今回は MVC アプリで同期的に使いたいので `.block()` しているが、
  本来は `Mono`/`Flux` のまま組み合わせて使うのが WebClient の本領。
- ジェネリクス (`List<User>` など) を受けるときは型情報が必要。
  WebClient は `bodyToFlux(User.class).collectList()`、RestClient は `body(new ParameterizedTypeReference<List<User>>(){})`。

---

## テスト

```bash
gradle test
```

`UserProxyControllerTest` は `@WebMvcTest` でコントローラ層だけを起動し、`WebClient`/`RestClient` 実装は
`@MockitoBean` で差し替える。そのため Mock Server を起動しなくてもルーティングと JSON 変換を検証できる。
