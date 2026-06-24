package com.example.client.domain;

import java.util.List;

// 外部API呼び出しの「ポート」。WebClient 版と RestClient 版が同じインターフェースを実装することで、
// コントローラ側から見た使い方を揃え、実装 (クライアント) の違いだけを比較できるようにする。
public interface UserApiClient {

  List<User> findAll();

  User findById(Long id);

  User create(User user);
}
