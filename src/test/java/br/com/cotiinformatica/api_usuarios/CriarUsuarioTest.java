package br.com.cotiinformatica.api_usuarios;

import br.com.cotiinformatica.api_usuarios.dtos.CriarUsuarioRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Testes de integração para criação de usuário.")
public class CriarUsuarioTest extends ApiUsuariosApplicationTests {

    @Test
    @DisplayName("Deve criar um usuário válido com sucesso.")
    public void criarUsuarioComSucesso() throws Exception {

        //Preenchendo os dados do DTO para criar um usuário
        var request = new CriarUsuarioRequest(
                "Usuário teste",
                "usuario"+ UUID.randomUUID() +"@gmail.com",
                "@Teste2026"
        );

        //Transformando os dados em JSON
        var json = objectMapper.writeValueAsString(request);

        //Fazendo uma chamada para o ENDPOINT de cadastro de usuário na API
        mockMvc.perform(post("/api/v1/usuarios/criar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated()); //Deve retornar HTTP 201
    }

    @Test
    @DisplayName("Não deve criar um usuário com email já existente.")
    public void criarUsuarioEmailExistente()  throws Exception {

        // Preenchendo os dados do primeiro DTO para criar um usuário
        var email = "usuario" + UUID.randomUUID() + "@gmail.com";
        var request1 = new CriarUsuarioRequest(
                "Usuário teste 1",
                email,
                "@Teste2026"
        );

        // Transformando os dados em JSON
        var json1 = objectMapper.writeValueAsString(request1);

        // Fazendo a primeira chamada para criar o usuário
        mockMvc.perform(post("/api/v1/usuarios/criar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json1))
                .andExpect(status().isCreated());

        // Tentando criar outro usuário com o mesmo email
        var request2 = new CriarUsuarioRequest(
                "Usuário teste 2",
                email,
                "@Teste2026"
        );

        var json2 = objectMapper.writeValueAsString(request2);

        // Fazendo a segunda chamada com email duplicado
        mockMvc.perform(post("/api/v1/usuarios/criar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json2))
                .andExpect(status().isConflict()); // Deve retornar HTTP 409

    }

    @Test
    @DisplayName("Não deve criar um usuário com senha fraca.")
    public void criarUsuarioSenhaFraca() throws Exception {

        // Preenchendo os dados do DTO com senha fraca (sem maiúscula)
        var request = new CriarUsuarioRequest(
                "Usuário teste",
                "usuario" + UUID.randomUUID() + "@gmail.com",
                "@teste2026" // Senha sem letra maiúscula
        );

        var json = objectMapper.writeValueAsString(request);

        // Fazendo uma chamada para o ENDPOINT de cadastro de usuário
        mockMvc.perform(post("/api/v1/usuarios/criar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest()); // Deve retornar HTTP 400

    }
}
