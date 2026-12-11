
package com.example.demo.services;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final String remetente;

    public EmailService(
            JavaMailSender mailSender,
            TemplateEngine templateEngine,
            @Value("${app.mail.from}") String remetente) {

        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.remetente = remetente;
    }

    // ==========================================
    // ENVIO DE EMAIL EM TEXTO SIMPLES
    // ==========================================

    public void enviarEmailTexto(
            String para,
            String assunto,
            String corpo) {

        SimpleMailMessage mensagem = new SimpleMailMessage();

        mensagem.setFrom(remetente);
        mensagem.setTo(para);
        mensagem.setSubject(assunto);
        mensagem.setText(corpo);

        mailSender.send(mensagem);
    }

    public void enviarEmailComAnexo(
            String para,
            String assunto,
            String corpo,
            String nomeArquivo,
            byte[] anexo) throws MessagingException {

        MimeMessage mensagem = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(
                mensagem,
                true,
                "UTF-8"
        );

        helper.setFrom(remetente);
        helper.setTo(para);
        helper.setSubject(assunto);
        helper.setText(corpo);
        helper.addAttachment(nomeArquivo, new ByteArrayResource(anexo));

        mailSender.send(mensagem);
    }

    // ==========================================
    // ENVIO DE EMAIL COM TEMPLATE HTML
    // ==========================================

    public void enviarEmailComTemplate(
            String para,
            String assunto,
            String template,
            Map<String, Object> variaveis)
            throws MessagingException {

        Context contexto = new Context();

        contexto.setVariables(variaveis);

        String html = templateEngine.process(
                template,
                contexto
        );

        MimeMessage mensagem = mailSender.createMimeMessage();

        MimeMessageHelper helper = new MimeMessageHelper(
                mensagem,
                true,
                "UTF-8"
        );

        helper.setFrom(remetente);
        helper.setTo(para);
        helper.setSubject(assunto);
        helper.setText(html, true);

        mailSender.send(mensagem);
    }
}
