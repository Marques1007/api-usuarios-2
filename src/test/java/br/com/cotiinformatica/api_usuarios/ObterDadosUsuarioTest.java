package br.com.cotiinformatica.api_usuarios;

import br.com.cotiinformatica.api_usuarios.dtos.AutenticarUsuarioRequest;
import br.com.cotiinformatica.api_usuarios.dtos.CriarUsuarioRequest;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Testes de integração para obter dados do usuário.")
public class ObterDadosUsuarioTest extends ApiUsuariosApplicationTests {

    @Test
    @DisplayName("Deve obter os dados do usuário autenticado com sucesso.")
    public void obterDadosComSucesso() throws Exception {

        // Criando um novo usuário para teste
        var email = "usuario" + UUID.randomUUID() + "@gmail.com";
        var senha = "@Teste2026";
        var nome = "Usuário teste";

        var criarRequest = new CriarUsuarioRequest(nome, email, senha);
        var criarJson = objectMapper.writeValueAsString(criarRequest);

        // Criando o usuário
        mockMvc.perform(post("/api/v1/usuarios/criar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(criarJson))
                .andExpect(status().isCreated());

        // Autenticando o usuário para obter o token
        var autenticarRequest = new AutenticarUsuarioRequest(email, senha);
        var autenticarJson = objectMapper.writeValueAsString(autenticarRequest);

        var autenticarResponse = mockMvc.perform(post("/api/v1/usuarios/autenticar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(autenticarJson))
                .andExpect(status().isOk())
                .andReturn();

        // Extraindo o token da resposta de autenticação
        var resposta = autenticarResponse.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(resposta);
        var token = jsonNode.get("token").asText();

        // Fazendo a chamada para obter-dados com o token no header Authorization
        mockMvc.perform(get("/api/v1/usuarios/obter-dados")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()) // HTTP 200
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.nome", is(nome)))
                .andExpect(jsonPath("$.email", is(email)))
                .andExpect(jsonPath("$.perfil", notNullValue()));
    }

    @Test
    @DisplayName("Não deve obter dados para usuario não autenticado.")
    public void obterDadosUsuarioNaoAutenticado() throws Exception {

        // Tentando acessar o endpoint obter-dados sem o token
        mockMvc.perform(get("/api/v1/usuarios/obter-dados"))
                .andExpect(status().isUnauthorized()); // HTTP 401 (pois o token é null)
    }
}
