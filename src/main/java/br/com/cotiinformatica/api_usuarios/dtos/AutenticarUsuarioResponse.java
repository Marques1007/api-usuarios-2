package br.com.cotiinformatica.api_usuarios.dtos;
//dados que serão respondidos para o frontend

import java.time.LocalDateTime;

public record AutenticarUsuarioResponse(

        String menasgem,
        Integer usuarioId,
        String nome,
        String email,
        String perfil,
        LocalDateTime dataHoraAcesso,
        String token

) {
}
