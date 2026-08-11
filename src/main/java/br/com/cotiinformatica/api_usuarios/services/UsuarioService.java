package br.com.cotiinformatica.api_usuarios.services;

import br.com.cotiinformatica.api_usuarios.components.CryptoComponent;
import br.com.cotiinformatica.api_usuarios.components.JwtTokenComponent;
import br.com.cotiinformatica.api_usuarios.dtos.*;
import br.com.cotiinformatica.api_usuarios.entities.Perfil;
import br.com.cotiinformatica.api_usuarios.entities.Usuario;
import br.com.cotiinformatica.api_usuarios.exceptions.AcessoNegadoException;
import br.com.cotiinformatica.api_usuarios.exceptions.EmailJaCadastradoException;
import br.com.cotiinformatica.api_usuarios.repositories.PerfilRepository;
import br.com.cotiinformatica.api_usuarios.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UsuarioService {

    @Autowired //Injeção de dependência
    private UsuarioRepository usuarioRepository;

    @Autowired //Injeção de dependência
    private PerfilRepository perfilRepository;

    @Autowired //Injeção de dependência
    private CryptoComponent cryptoComponent;

    @Autowired //Injeção de dependência
    private JwtTokenComponent jwtTokenComponent;

    /*
        Método para criar um usuário
     */
    public CriarUsuarioResponse criarUsuario(CriarUsuarioRequest request) throws Exception {

        //Verificar se o email já está cadastrado no banco de dados
        if(usuarioRepository.existsByEmail(request.email())) {
            throw new EmailJaCadastradoException("O email informado já existe. Tente outro.");
        }

        //Criando um novo usuário
        var usuario = new Usuario();

        usuario.setNome(request.nome());
        usuario.setEmail(request.email());
        usuario.setSenha(cryptoComponent.sha256(request.senha()));
        usuario.setDataHoraCadastro(LocalDateTime.now());

        //Verificar se o banco de dados possui um perfil cadastrado com o nome 'Operador'
        var perfil = perfilRepository.findByNome("Operador");

        if(perfil == null) { //Se perfil não foi encontrado
            perfil = new Perfil(); //Criando o perfil
            perfil.setNome("Operador");

            //Cadastrando o perfil no banco de dados
            perfilRepository.save(perfil);
        }

        //Associar o usuário ao perfil
        usuario.setPerfil(perfil);

        //Salvando o usuário no banco de dados
        usuarioRepository.save(usuario);

        //Retornar os dados do DTO de resposta
        return new CriarUsuarioResponse(
                "Usuário cadastrado com sucesso.",
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                perfil.getNome(),
                LocalDateTime.now()
        );
    }

    /*
        Método para autenticar um usuário
     */
    public AutenticarUsuarioResponse autenticarUsuario(AutenticarUsuarioRequest request) throws Exception {

        //Criptografar a senha enviada pelo usuário
        var senhaCriptografada = cryptoComponent.sha256(request.senha());

        //Buscar o usuário no banco de dados através do email e da senha
        var usuario = usuarioRepository.findByEmailAndSenha(request.email(), senhaCriptografada);

        //Verificar se o usuário não foi encontrado
        if(usuario == null) {
            throw new AcessoNegadoException("Acesso negado. Verifique os dados informados.");
        }

        //Gerando o token do usuário
        var token = jwtTokenComponent.generateToken(usuario.getEmail(), usuario.getPerfil().getNome());

        //Retornando os dados da resposta
        return new AutenticarUsuarioResponse(
                "Usuário autenticado com sucesso",
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil().getNome(),
                LocalDateTime.now(),
                token
        );
    }

    /* metodo para retornar os dados de um ususario com base no email informado
    que foi obtido no token
     */
    public DadosUsuarioResponse obterDados(String email) throws Exception {
        //Buscar o usuário no banco de dados através do email
        var usuario = usuarioRepository.findByEmail(email);

        //Verificar se o usuário não foi encontrado
        if(usuario == null) {
            throw new AcessoNegadoException("Usuário não encontrado.");
        }

        //Retornando os dados da resposta
        return new DadosUsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil().getNome()
        );
    }

}
