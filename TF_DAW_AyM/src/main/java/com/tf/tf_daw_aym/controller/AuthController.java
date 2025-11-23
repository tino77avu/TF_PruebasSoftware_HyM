package com.tf.tf_daw_aym.controller;

import com.tf.tf_daw_aym.entity.Usuario;
import com.tf.tf_daw_aym.service.RecuperacionContrasenaService;
import com.tf.tf_daw_aym.service.SessionService;
import com.tf.tf_daw_aym.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RecuperacionContrasenaService recuperacionContrasenaService;
    
    @Autowired
    private SessionService sessionService;

    // ========= LOGIN (PÁGINA NUEVA) =========
    @GetMapping("/login")
    public String login(@RequestParam(required = false) String error, Model model) {
        // Si hay un parámetro error en la URL, agregar mensaje de error
        if (error != null) {
            model.addAttribute("error", "Credenciales inválidas.");
        }
        return "login"; // -> templates/login.html
    }

    @PostMapping("/login")
    public String procesarLogin(@RequestParam("usuario") String usuario,
                                @RequestParam("clave") String clave,
                                HttpSession session,
                                RedirectAttributes ra) {
        if (usuario == null || usuario.isBlank() || clave == null || clave.isBlank()) {
            ra.addFlashAttribute("error", "Usuario y contraseña son obligatorios.");
            return "redirect:/login";
        }
        
        // Validar credenciales usando el servicio
        // El parámetro "usuario" debe ser el correo electrónico
        Optional<Usuario> usuarioOpt = usuarioService.validarCredenciales(usuario, clave);
        
        if (usuarioOpt.isPresent()) {
            Usuario usuarioLogueado = usuarioOpt.get();
            // Guardar usuario en sesión
            sessionService.guardarUsuarioEnSesion(session, usuarioLogueado);
            // Actualizar último acceso
            usuarioService.actualizarUltimoAcceso(usuarioLogueado);
            ra.addFlashAttribute("msg", "Bienvenido, " + usuarioLogueado.getNombreCompleto() + "!");
            return "redirect:/AyMDesigner";
        }
        
        ra.addFlashAttribute("error", "Credenciales inválidas.");
        return "redirect:/login";
    }

    // ========= LOGOUT =========
    @PostMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes ra) {
        sessionService.eliminarUsuarioDeSesion(session);
        session.invalidate();
        ra.addFlashAttribute("msg", "Has cerrado sesión correctamente.");
        return "redirect:/AyMDesigner";
    }
    
    // ========= VERIFICAR SESIÓN (API) =========
    @GetMapping("/api/verificar-sesion")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> verificarSesion(HttpSession session) {
        Map<String, Object> respuesta = new HashMap<>();
        Usuario usuario = sessionService.obtenerUsuarioDeSesion(session);
        respuesta.put("estaLogueado", usuario != null);
        return ResponseEntity.ok(respuesta);
    }
    
    // ========= RECUPERAR =========
    @GetMapping("/recuperar")
    public String recuperar() { return "recuperar"; }

    @PostMapping("/recuperar")
    public String procesarRecuperar(@RequestParam("correo") String correo,
                                    RedirectAttributes ra) {
        ra.addFlashAttribute("msg", "Se ha enviado un enlace de recuperación a su correo.");
        return "redirect:/recuperar";
    }

    // ========= RECUPERAR CONTRASEÑA =========
    @GetMapping("/recuperar-contrasena")
    public String recuperarContrasena() { return "recuperar-contrasena"; }

    @PostMapping("/recuperar-contrasena/codigo")
    public ResponseEntity<?> solicitarCodigo(@RequestBody Map<String, String> payload,
                                             HttpServletRequest request) {
        String correo = payload != null ? payload.get("correo") : null;
        try {
            recuperacionContrasenaService.solicitarCodigo(correo, request.getRemoteAddr());
            return ResponseEntity.ok(Map.of("mensaje", "Se envió un código de verificación a tu correo."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/recuperar-contrasena")
    public String procesarRecuperarContrasena(@RequestParam("correo") String correo,
                                              @RequestParam("codigo") String codigo,
                                              @RequestParam("nueva") String nueva,
                                              @RequestParam("confirmacion") String confirmacion,
                                              RedirectAttributes ra,
                                              Model model) {
        Map<String, String> errores = new HashMap<>();
        Map<String, String> valores = new HashMap<>();

        String correoLimpio = correo != null ? correo.trim() : "";
        String codigoLimpio = codigo != null ? codigo.trim() : "";
        String nuevaPwd = nueva != null ? nueva.trim() : "";
        String confirmPwd = confirmacion != null ? confirmacion.trim() : "";

        if (!correoLimpio.isEmpty()) {
            valores.put("correo", correoLimpio);
        }
        if (!codigoLimpio.isEmpty()) {
            valores.put("codigo", codigoLimpio);
        }

        if (correoLimpio.isEmpty()) {
            errores.put("correo", "El correo es obligatorio.");
        } else if (!correoLimpio.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            errores.put("correo", "El formato del correo electrónico no es válido.");
        }

        if (codigoLimpio.isEmpty()) {
            errores.put("codigo", "Debe ingresar el código de validación.");
        } else if (codigoLimpio.length() < 4) {
            errores.put("codigo", "El código debe tener al menos 4 caracteres.");
        }

        if (nuevaPwd.isEmpty()) {
            errores.put("nueva", "La nueva contraseña es obligatoria.");
        } else {
            if (nuevaPwd.length() < 8) {
                errores.put("nueva", "La contraseña debe tener al menos 8 caracteres.");
            } else if (!nuevaPwd.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&._-])[A-Za-z\\d@$!%*?&._-]{8,}$")) {
                errores.put("nueva", "La contraseña debe incluir mayúsculas, minúsculas, números y un símbolo.");
            }
        }

        if (confirmPwd.isEmpty()) {
            errores.put("confirmacion", "Debe confirmar la nueva contraseña.");
        } else if (!confirmPwd.equals(nuevaPwd)) {
            errores.put("confirmacion", "Las contraseñas no coinciden.");
        }

        if (!errores.isEmpty()) {
            model.addAttribute("errores", errores);
            model.addAttribute("valores", valores);
            return "recuperar-contrasena";
        }

        try {
            recuperacionContrasenaService.validarCodigoYCambiarContrasena(correoLimpio, codigoLimpio, nuevaPwd);
            ra.addFlashAttribute("msg", "La contraseña fue actualizada con éxito.");
            return "redirect:/recuperar-contrasena";
        } catch (IllegalArgumentException e) {
            String mensaje = e.getMessage() != null ? e.getMessage() : "Datos inválidos.";
            if (mensaje.toLowerCase().contains("correo")) {
                errores.put("correo", mensaje);
            } else {
                errores.put("codigo", mensaje);
            }
        } catch (Exception e) {
            errores.put("codigo", "Ocurrió un error al procesar la solicitud. Intenta nuevamente.");
        }

        model.addAttribute("errores", errores);
        model.addAttribute("valores", valores);
        return "recuperar-contrasena";
    }

    // ========= CAMBIAR CONTRASEÑA =========
    @GetMapping("/cambiar-contrasena")
    public String cambiarContrasena() { return "cambiar-contrasena"; }

    @PostMapping("/cambiar-contrasena")
    public String procesarCambioContrasena(@RequestParam("correo") String correo,
                                           @RequestParam("codigo") String codigo,
                                           @RequestParam("nueva") String nueva,
                                           @RequestParam("confirmacion") String confirmacion,
                                           RedirectAttributes ra) {
        if (correo == null || correo.isBlank()) {
            ra.addFlashAttribute("error", "El correo es obligatorio."); return "redirect:/cambiar-contrasena";
        }
        if (codigo == null || codigo.isBlank()) {
            ra.addFlashAttribute("error", "Debe ingresar el código de validación."); return "redirect:/cambiar-contrasena";
        }
        if (!nueva.equals(confirmacion)) {
            ra.addFlashAttribute("error", "La confirmación no coincide con la nueva contraseña."); return "redirect:/cambiar-contrasena";
        }
        if (nueva.length() < 6) {
            ra.addFlashAttribute("error", "La nueva contraseña debe tener al menos 6 caracteres."); return "redirect:/cambiar-contrasena";
        }
        ra.addFlashAttribute("msg", "La clave fue actualizada con éxito.");
        return "redirect:/cambiar-contrasena";
    }

    // ========= REGISTRO =========
    @GetMapping("/registro")
    public String registro() { return "registro"; }

    @PostMapping("/registro")
    public String procesarRegistro(@RequestParam("nombre") String nombre,
                                   @RequestParam("correo") String correo,
                                   @RequestParam(required = false) String telefono,
                                   @RequestParam("password") String password,
                                   @RequestParam("confirmPassword") String confirmPassword,
                                   @RequestParam(required = false) String politica,
                                   RedirectAttributes ra,
                                   Model model) {

        Map<String, String> errores = new HashMap<>();
        Map<String, String> valores = new HashMap<>();
        String errorGeneral = null;

        String nombreLimpio = nombre != null ? nombre.trim() : "";
        String correoLimpio = correo != null ? correo.trim() : "";
        String telefonoLimpio = telefono != null ? telefono.trim() : "";

        if (!nombreLimpio.isEmpty()) {
            valores.put("nombre", nombreLimpio);
        }
        if (!correoLimpio.isEmpty()) {
            valores.put("correo", correoLimpio);
        }
        if (!telefonoLimpio.isEmpty()) {
            valores.put("telefono", telefonoLimpio);
        }
        // Guardar contraseñas para mantener valores en caso de error
        if (password != null && !password.isBlank()) {
            valores.put("password", password);
        }
        if (confirmPassword != null && !confirmPassword.isBlank()) {
            valores.put("confirmPassword", confirmPassword);
        }
        if (politica != null) {
            valores.put("politica", "on");
        }

        // Validaciones básicas
        if (nombreLimpio.isEmpty()) {
            errores.put("nombre", "El nombre es obligatorio.");
        }
        if (correoLimpio.isEmpty()) {
            errores.put("correo", "El correo es obligatorio.");
        }
        if (telefonoLimpio.isEmpty()) {
            errores.put("telefono", "El teléfono es obligatorio.");
        } else if (!telefonoLimpio.matches("^\\d{6,15}$")) {
            errores.put("telefono", "El teléfono debe tener entre 6 y 15 dígitos numéricos.");
        }
        if (password == null || password.isBlank()) {
            errores.put("password", "La contraseña es obligatoria.");
        }
        if (password != null && !password.isBlank() && password.length() < 8) {
            errores.put("password", "La contraseña debe tener al menos 8 caracteres.");
        }
        if (password != null && !password.isBlank() && password.length() >= 8
                && !password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&._-])[A-Za-z\\d@$!%*?&._-]{8,}$")) {
            errores.put("password", "La contraseña debe incluir mayúsculas, minúsculas, números y un símbolo.");
        }
        if (confirmPassword == null || confirmPassword.isBlank()) {
            errores.put("confirmPassword", "Debes confirmar la contraseña.");
        }
        if (password != null && confirmPassword != null && !password.equals(confirmPassword)) {
            errores.put("confirmPassword", "Las contraseñas no coinciden.");
        }
        if (politica == null) {
            errores.put("politica", "Debe aceptar la política de privacidad.");
        }

        // Validar formato de email
        if (!correoLimpio.isEmpty() && !correoLimpio.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            errores.put("correo", "El formato del correo electrónico no es válido.");
        }

        // Validar que el nombre no exista en la BD
        if (!nombreLimpio.isEmpty() && usuarioService.existeNombreCompleto(nombreLimpio)) {
            errores.put("nombre", "El nombre completo ya está registrado en el sistema.");
        }
        
        // Validar que el correo no exista en la BD (case insensitive)
        if (!correoLimpio.isEmpty() && correoLimpio.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            if (usuarioService.existeCorreo(correoLimpio)) {
                errores.put("correo", "El correo electrónico ya está registrado en el sistema.");
            }
        }

        if (!errores.isEmpty()) {
            model.addAttribute("errores", errores);
            model.addAttribute("valores", valores);
            return "registro";
        }

        try {
            // Registrar usuario en la base de datos
            Usuario nuevoUsuario = usuarioService.registrarUsuario(
                nombreLimpio,
                correoLimpio,
                password
            );

            ra.addFlashAttribute("msg", "¡Usuario registrado con éxito! Ya puedes iniciar sesión.");
            return "redirect:/login";

        } catch (IllegalArgumentException e) {
            String mensaje = e.getMessage() != null ? e.getMessage() : "No fue posible registrar al usuario.";
            if (mensaje.toLowerCase().contains("correo")) {
                errores.put("correo", mensaje);
            } else {
                errorGeneral = mensaje;
            }
        } catch (Exception e) {
            errorGeneral = "Error interno del servidor. Por favor, inténtalo de nuevo.";
        }

        if (!errores.isEmpty()) {
            model.addAttribute("errores", errores);
        }
        if (!valores.isEmpty()) {
            model.addAttribute("valores", valores);
        }
        if (errorGeneral != null) {
            model.addAttribute("errorGeneral", errorGeneral);
        }
        return "registro";
    }
}
