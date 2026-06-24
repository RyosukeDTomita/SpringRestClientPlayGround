# CLAUDE.md

## コメントを勝手に消さないで

このリポジトリは学習目的です。
ユーザが記入したコメントは学習時のメモのため、消さないでください。

---

## Java / Spring Boot

- Spring Boot プロジェクトでは、常にモダンな Spring Boot イディオム（例: `@SpringBootApplication`、auto-configuration）を使用すること。`AnnotationConfigApplicationContext` などのレガシーなアプローチは使わない。
- HTTP クライアントは `WebClient` と `RestClient` の2種類を比較対象として扱う。`RestTemplate` は本プロジェクトでは扱わない。
