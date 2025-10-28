package com.centralclim.Centralclim.service;

import com.centralclim.Centralclim.dto.LoginRequest;
import com.centralclim.Centralclim.dto.LoginResponse;
import com.centralclim.Centralclim.model.Perfil;
import com.centralclim.Centralclim.model.Usuario;
import com.centralclim.Centralclim.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime; // <-- IMPORT NECESSÁRIO
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EmailService emailService;

    // LOGIN
    public LoginResponse autenticar(LoginRequest loginRequest) {
        Usuario usuario = usuarioRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado!"));

        if (!usuario.getSenha().equals(loginRequest.getSenha())) {
            throw new RuntimeException("Senha inválida!");
        }

        return new LoginResponse(usuario.getId(), usuario.getNome(), usuario.getPerfil());
    }

    // LISTAR TODOS
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    // LISTAR SOMENTE FUNCIONÁRIOS
    public List<Usuario> listarFuncionarios() {
        return usuarioRepository.findByPerfil(Perfil.FUNCIONARIO);
    }

    // BUSCAR POR ID
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado!"));
    }

    // CRIAR OU ATUALIZAR
    public Usuario salvar(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }

    // DELETAR
    public void deletarUsuario(Long id) {
        usuarioRepository.deleteById(id);
    }

    // REGISTRO DE USUÁRIO
    public Usuario registrar(Usuario usuario) {
        String verificationCode = generateRandomCode();
        usuario.setVerificationCode(verificationCode);
        usuario.setEnabled(true); // O usuário começa como não habilitado
        Usuario novoUsuario = usuarioRepository.save(usuario);

        // Envia o e-mail de verificação
        emailService.sendVerificationCode(novoUsuario.getEmail(), verificationCode);

        return novoUsuario;
    }

    // VERIFICAÇÃO DE CÓDIGO
    public boolean verificarCodigo(String code) {

        return usuarioRepository.findByVerificationCode(code).map(usuario -> {
            usuario.setEnabled(true);
            usuario.setVerificationCode(null); // Limpa o código após a verificação
            usuarioRepository.save(usuario);
            return true;
        }).orElse(false);
    }

    private String generateRandomCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000); // Gera um código de 6 dígitos
        return String.valueOf(code);
    }

    // BUSCAR POR EMAIL (Usa findByEmail original)
    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("E-mail não encontrado para recuperação."));
    }

    // LÓGICA COMPLETA DE SOLICITAR RECUPERAÇÃO DE SENHA
    public void solicitarRecuperacao(String email) {

        // 1. Encontra o usuário (usando findByEmail original)
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("E-mail não cadastrado em nossa base."));

        // 2. Gerar Código de Recuperação e Definir Expiração
        String recoveryCode = generateRandomCode(); // Reutilizando o gerador de 6 dígitos

        // O código expira em 1 hora
        LocalDateTime expiracao = LocalDateTime.now().plusHours(1);

        // 3. Salvar Código e Expiração no Banco de Dados
        usuario.setRecoveryToken(recoveryCode);
        usuario.setTokenExpirationDate(expiracao);
        usuarioRepository.save(usuario);

        // 4. Enviar E-mail com o Código de Recuperação
        emailService.sendVerificationCode(usuario.getEmail(), recoveryCode);

        System.out.println("E-mail: " + email + " encontrado. Código de recuperação enviado: " + recoveryCode);
    }
}