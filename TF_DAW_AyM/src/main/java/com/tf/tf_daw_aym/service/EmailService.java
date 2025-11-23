package com.tf.tf_daw_aym.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    public void enviarCodigoRecuperacion(String destinatario, String codigo) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(destinatario);
        message.setSubject("Código de recuperación de contraseña");
        message.setText("""
                Hola,

                Hemos recibido una solicitud para restablecer tu contraseña.
                Utiliza el siguiente código para completar el proceso:

                Código de verificación: %s

                Este código expirará en 15 minutos.

                Si no solicitaste este código, puedes ignorar este mensaje.

                Atentamente,
                Equipo de AyM Designers
                """.formatted(codigo));

        try {
            mailSender.send(message);
        } catch (MailException e) {
            log.error("No se pudo enviar el correo de recuperación a {}", destinatario, e);
            throw new RuntimeException("No se pudo enviar el correo de verificación. Intenta nuevamente más tarde.");
        }
    }
}

