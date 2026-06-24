package com.example.client.controller.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// POST /proxy/{client}/users のリクエストボディ。
// id はサーバ (Mock) 側で採番される想定なので受け取らない。
public record CreateUserRequest(
    @NotBlank String name, @NotBlank @Email String email) {}
