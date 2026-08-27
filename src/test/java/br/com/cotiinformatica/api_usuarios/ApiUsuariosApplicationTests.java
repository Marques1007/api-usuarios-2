package br.com.cotiinformatica.api_usuarios;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Profile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test") //executando o /application-test.yml (depois do traço
class ApiUsuariosApplicationTests {

    //Permite executar os endpoints da API
    @Autowired
    protected MockMvc mockMvc;

    //Permite manipular dados em formato JSON
    @Autowired
    protected ObjectMapper objectMapper;
}
