package com.tf.tf_daw_aym.service;

import com.tf.tf_daw_aym.entity.RecuperacionContrasena;
import com.tf.tf_daw_aym.entity.Usuario;
import com.tf.tf_daw_aym.repository.RecuperacionContrasenaRepository;
import com.tf.tf_daw_aym.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class RecuperacionContrasenaService {

    private static final String CODIGO_CHARSET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@$!%*?&-_.";
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final int CODIGO_LENGTH = 10;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RecuperacionContrasenaRepository recuperacionContrasenaRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private UsuarioService usuarioService;

    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public void solicitarCodigo(String correo, String ipOrigen) {
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("El correo es obligatorio.");
        }

        String correoLimpio = correo.trim();
        if (!EMAIL_PATTERN.matcher(correoLimpio).matches()) {
            throw new IllegalArgumentException("El formato del correo electrónico no es válido.");
        }

        Optional<Usuario> usuarioOpt = usuarioRepository.findByCorreoIgnoreCase(correoLimpio);
        if (usuarioOpt.isEmpty()) {
            throw new IllegalArgumentException("No se encontró un usuario registrado con ese correo electrónico.");
        }

        Usuario usuario = usuarioOpt.get();

        String codigo = generarCodigo();

        emailService.enviarCodigoRecuperacion(correoLimpio, codigo);

        RecuperacionContrasena recuperacion = new RecuperacionContrasena();
        recuperacion.setUsuario(usuario);
        recuperacion.setCodigoVerificacion(codigo);
        recuperacion.setFechaSolicitud(LocalDateTime.now());
        recuperacion.setFechaExpiracion(LocalDateTime.now().plusMinutes(15));
        recuperacion.setUsado(0);
        recuperacion.setIpOrigen(ipOrigen);
        recuperacion.setMedioEnvio("Email");
        recuperacion.setFechaCreacion(LocalDateTime.now());
        recuperacion.setFechaActualizacion(LocalDateTime.now());

        recuperacionContrasenaRepository.save(recuperacion);
    }

    @Transactional(dontRollbackOn = IllegalArgumentException.class)
    public void validarCodigoYCambiarContrasena(String correo, String codigo, String nuevaContrasena) {
        if (correo == null || codigo == null || nuevaContrasena == null) {
            throw new IllegalArgumentException("Datos incompletos para validar el código.");
        }

        String correoLimpio = correo.trim();
        String codigoLimpio = codigo.trim();

        Optional<Usuario> usuarioOpt = usuarioRepository.findByCorreoIgnoreCase(correoLimpio);
        if (usuarioOpt.isEmpty()) {
            throw new IllegalArgumentException("No se encontró un usuario con el correo proporcionado.");
        }
        Usuario usuario = usuarioOpt.get();

        Optional<RecuperacionContrasena> recuperacionOpt =
                recuperacionContrasenaRepository.findTopByUsuarioAndCodigoVerificacionOrderByFechaSolicitudDesc(
                        usuario, codigoLimpio);

        if (recuperacionOpt.isEmpty()) {
            throw new IllegalArgumentException("El código ingresado no es válido.");
        }

        RecuperacionContrasena recuperacion = recuperacionOpt.get();

        LocalDateTime ahora = LocalDateTime.now();

        if (recuperacion.getUsado() != null) {
            if (recuperacion.getUsado() == 1) {
                throw new IllegalArgumentException("El código ya fue usado.");
            }
            if (recuperacion.getUsado() == 2) {
                throw new IllegalArgumentException("El código ya no es válido.");
            }
        }

        if (recuperacion.getFechaExpiracion() != null && !recuperacion.getFechaExpiracion().isAfter(ahora)) {
            recuperacion.setUsado(2);
            recuperacion.setFechaActualizacion(ahora);
            recuperacionContrasenaRepository.save(recuperacion);
            throw new IllegalArgumentException("El código ha vencido. Solicita uno nuevo.");
        }

        usuarioService.actualizarContrasena(usuario, nuevaContrasena);

        recuperacion.setUsado(1);
        recuperacion.setFechaUso(ahora);
        recuperacion.setFechaActualizacion(ahora);
        recuperacionContrasenaRepository.save(recuperacion);
    }

    private String generarCodigo() {
        StringBuilder codigo = new StringBuilder(CODIGO_LENGTH);
        for (int i = 0; i < CODIGO_LENGTH; i++) {
            int index = secureRandom.nextInt(CODIGO_CHARSET.length());
            codigo.append(CODIGO_CHARSET.charAt(index));
        }
        return codigo.toString();
    }
}

