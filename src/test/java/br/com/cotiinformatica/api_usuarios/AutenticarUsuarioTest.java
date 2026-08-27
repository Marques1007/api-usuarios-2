package br.com.cotiinformatica.api_usuarios;

import br.com.cotiinformatica.api_usuarios.dtos.AutenticarUsuarioRequest;
import br.com.cotiinformatica.api_usuarios.dtos.CriarUsuarioRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Testes de integração para autenticação de usuário.")
public class AutenticarUsuarioTest extends ApiUsuariosApplicationTests {

    @Test
    @DisplayName("Deve autenticar um usuário válido com sucesso.")
    public void autenticarUsuarioComSucesso() throws Exception {

        // Criando um novo usuário para teste
        var email = "usuario" + UUID.randomUUID() + "@gmail.com";
        var senha = "@Teste2026";
        
        var criarRequest = new CriarUsuarioRequest(
                "Usuário teste",
                email,
                senha
        );

        var criarJson = objectMapper.writeValueAsString(criarRequest);

        // Criando o usuário
        mockMvc.perform(post("/api/v1/usuarios/criar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(criarJson))
                .andExpect(status().isCreated());

        // Agora autenticando o usuário criado
        var autenticarRequest = new AutenticarUsuarioRequest(email, senha);
        var autenticarJson = objectMapper.writeValueAsString(autenticarRequest);

        // Fazendo uma chamada para o ENDPOINT de autenticação
        mockMvc.perform(post("/api/v1/usuarios/autenticar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(autenticarJson))
                .andExpect(status().isOk()) // HTTP 200
                .andExpect(jsonPath("$.menasgem", containsString("sucesso")))
                .andExpect(jsonPath("$.email", is(email)))
                .andExpect(jsonPath("$.token", notNullValue()));
    }

    @Test
    @DisplayName("Não deve permitir o acesso de usuário inválido.")
    public void acessoNegadoUsuarioInvalido() throws Exception {

        // Tentando autenticar com email e senha inválidos (usuário inexistente)
        var autenticarRequest = new AutenticarUsuarioRequest(
                "usuario_invalido" + UUID.randomUUID() + "@gmail.com",
                "@SenhaInvalida123"
        );

        var json = objectMapper.writeValueAsString(autenticarRequest);

        // Fazendo uma chamada para o ENDPOINT de autenticação
        mockMvc.perform(post("/api/v1/usuarios/autenticar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isUnauthorized()) // HTTP 401
                .andExpect(jsonPath("$", containsString("Acesso negado")));
    }
}

