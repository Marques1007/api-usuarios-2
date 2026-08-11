package br.com.cotiinformatica.api_usuarios.controllers;

import br.com.cotiinformatica.api_usuarios.components.JwtTokenComponent;
import br.com.cotiinformatica.api_usuarios.dtos.AutenticarUsuarioRequest;
import br.com.cotiinformatica.api_usuarios.dtos.CriarUsuarioRequest;
import br.com.cotiinformatica.api_usuarios.exceptions.AcessoNegadoException;
import br.com.cotiinformatica.api_usuarios.exceptions.EmailJaCadastradoException;
import br.com.cotiinformatica.api_usuarios.services.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuariosController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private JwtTokenComponent jwtTokenComponent;

    @PostMapping("criar")
    public ResponseEntity<?> criar(@Valid @RequestBody CriarUsuarioRequest request) {
        try {
            var response = usuarioService.criarUsuario(request);
            return ResponseEntity.status(201).body(response); //HTTP 201 (CREATED)
        }
        catch(EmailJaCadastradoException e) {
            return ResponseEntity.status(409).body(e.getMessage()); //HTTP 409 (CONFLICT)
        }
        catch(Exception e) {
            return ResponseEntity.status(500).body(e.getMessage()); //HTTP 500 SERVER ERROR
        }
    }

    @PostMapping("autenticar")
    public ResponseEntity<?> autenticar(@Valid @RequestBody AutenticarUsuarioRequest request) {
        try {
            var response = usuarioService.autenticarUsuario(request);
            return ResponseEntity.status(200).body(response); //HTTP 200 OK
        }
        catch(AcessoNegadoException e) {
            return ResponseEntity.status(401).body(e.getMessage()); //HTTP 401 UNAUTHORIZED
        }
        catch(Exception e) {
            return ResponseEntity.status(500).body(e.getMessage()); //HTTP 500 SERVER ERROR
        }
    }

    @GetMapping("obter-dados")
    public ResponseEntity<?> obterDados(HttpServletRequest request) {
        try {

            //Extraindo o email do usuário contido no TOKEN JWT
            var emailUsuario = jwtTokenComponent.getEmailUsuario(request);

            //Consultar os dados do usuário
            var response = usuarioService.obterDados(emailUsuario);

            return ResponseEntity.status(200).body(response); //HTTP 200 (OK)
        }
        catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage()); //HTTP 500 SERVER ERROR
        }
    }

}