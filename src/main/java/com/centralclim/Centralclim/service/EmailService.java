package com.centralclim.Centralclim.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value; // <-- NOVO IMPORT
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    // Injeta o email configurado como username do remetente
    @Value("${spring.mail.username}") // <-- O EMAIL DO REMETENTE
    private String emailRemetente; // <-- NOVO CAMPO

    public void sendVerificationCode(String to, String code) {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(emailRemetente);
        message.setTo(to);
        message.setSubject("CentralClim: Código de Verificação para Recuperação de Senha");
        message.setText("Você solicitou a recuperação de senha. Seu código de verificação é: " + code +
                "\n\nEste código é válido por 1 hora. Use-o no aplicativo para redefinir sua senha."); // <-- TEXTO MAIS DESCRITIVO

        try {
            mailSender.send(message);
            System.out.println("E-mail de recuperação enviado para: " + to);
        } catch (Exception e) {
            System.err.println("Falha ao enviar e-mail para " + to + ": " + e.getMessage());
            throw new RuntimeException("Falha no envio do e-mail de recuperação.");
        }
    }
}