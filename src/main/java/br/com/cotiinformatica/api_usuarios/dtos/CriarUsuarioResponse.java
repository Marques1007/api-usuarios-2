package br.com.cotiinformatica.api_usuarios.dtos;
//dados que serão respondidos para o frontend

import java.time.LocalDateTime;

public record CriarUsuarioResponse(

        String mensagem,
        Integer usuarioId,
        String nome,
        String email,
        String perfil,
        LocalDateTime dataHoraCadastro

) {
}
