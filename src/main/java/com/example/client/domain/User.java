package com.example.client.domain;

// 外部API (Mock Server) が返す/受け取るユーザー表現。
// record なので Jackson が JSON との相互変換に使える (フィールド名とJSONキーが一致する想定)。
public record User(Long id, String name, String email) {}
