package com.example.client.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.client.domain.User;
import com.example.client.domain.UserApiClient;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

// コントローラのルーティング/JSON変換だけを検証する。実際のHTTP呼び出し (WebClient/RestClient) は
// @MockitoBean で差し替えるので、Mock Server を起動しなくてもテストできる。
// UserApiClient 型のBeanが2つあるため、name でどちらを差し替えるか明示する。
@WebMvcTest(UserProxyController.class)
class UserProxyControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean(name = "webClientUserService")
  private UserApiClient webClientUserService;

  @MockitoBean(name = "restClientUserService")
  private UserApiClient restClientUserService;

  @Test
  void webclient_一覧を返す() throws Exception {
    when(webClientUserService.findAll())
        .thenReturn(
            List.of(
                new User(1L, "Alice", "alice@example.com"),
                new User(2L, "Bob", "bob@example.com")));

    mockMvc
        .perform(get("/proxy/webclient/users"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].name").value("Alice"));
  }

  @Test
  void restclient_1件を返す() throws Exception {
    when(restClientUserService.findById(2L)).thenReturn(new User(2L, "Bob", "bob@example.com"));

    mockMvc
        .perform(get("/proxy/restclient/users/2"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(2))
        .andExpect(jsonPath("$.email").value("bob@example.com"));
  }

  @Test
  void webclient_作成して201を返す() throws Exception {
    when(webClientUserService.create(any(User.class)))
        .thenReturn(new User(99L, "Carol", "carol@example.com"));

    mockMvc
        .perform(
            post("/proxy/webclient/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Carol","email":"carol@example.com"}
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(99))
        .andExpect(jsonPath("$.name").value("Carol"));
  }

  @Test
  void restclient_バリデーションエラーは400() throws Exception {
    // email が不正なので @Valid で弾かれ、外部API呼び出しに到達しない
    mockMvc
        .perform(
            post("/proxy/restclient/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Dave","email":"not-an-email"}
                    """))
        .andExpect(status().isBadRequest());
  }
}
