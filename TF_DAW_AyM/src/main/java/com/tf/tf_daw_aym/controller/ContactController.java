package com.tf.tf_daw_aym.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ContactController {

    @GetMapping("/contacto")
    public String contacto(Model model) {
        if (!model.containsAttribute("errores")) {
            model.addAttribute("valores", null);
        }
        return "contacto";
    }

    @PostMapping("/contacto")
    public String enviarContacto(@RequestParam String nombre,
                                 @RequestParam String correo,
                                 @RequestParam(required = false) String telefono,
                                 @RequestParam String motivo,
                                 @RequestParam String mensaje,
                                 RedirectAttributes ra,
                                 Model model) {

        java.util.Map<String, String> errores = new java.util.HashMap<>();
        java.util.Map<String, String> valores = new java.util.HashMap<>();

        String nombreLimpio = StringUtils.hasText(nombre) ? nombre.trim() : "";
        String correoLimpio = StringUtils.hasText(correo) ? correo.trim() : "";
        String telefonoLimpio = StringUtils.hasText(telefono) ? telefono.trim() : "";
        String motivoLimpio = StringUtils.hasText(motivo) ? motivo.trim() : "";
        String mensajeLimpio = StringUtils.hasText(mensaje) ? mensaje.trim() : "";

        if (StringUtils.hasText(nombreLimpio)) {
            valores.put("nombre", nombreLimpio);
        }
        if (StringUtils.hasText(correoLimpio)) {
            valores.put("correo", correoLimpio);
        }
        if (StringUtils.hasText(telefonoLimpio)) {
            valores.put("telefono", telefonoLimpio);
        }
        if (StringUtils.hasText(motivoLimpio)) {
            valores.put("motivo", motivoLimpio);
        }
        if (StringUtils.hasText(mensajeLimpio)) {
            valores.put("mensaje", mensajeLimpio);
        }

        if (!StringUtils.hasText(nombreLimpio)) {
            errores.put("nombre", "El nombre es obligatorio.");
        }
        if (!StringUtils.hasText(correoLimpio)) {
            errores.put("correo", "El correo es obligatorio.");
        } else if (!correoLimpio.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            errores.put("correo", "El formato del correo electrónico no es válido.");
        }

        if (StringUtils.hasText(telefonoLimpio) && !telefonoLimpio.matches("^\\d{6,15}$")) {
            errores.put("telefono", "El teléfono debe tener entre 6 y 15 dígitos.");
        }

        if (!StringUtils.hasText(motivoLimpio)) {
            errores.put("motivo", "Selecciona un motivo de contacto.");
        }

        if (!StringUtils.hasText(mensajeLimpio) || mensajeLimpio.length() < 10) {
            errores.put("mensaje", "El mensaje debe tener al menos 10 caracteres.");
        }

        if (!errores.isEmpty()) {
            model.addAttribute("errores", errores);
            model.addAttribute("valores", valores);
            return "contacto";
        }

        ra.addFlashAttribute("ok", "¡Gracias! Hemos recibido tu mensaje y te contactaremos pronto.");
        return "redirect:/contacto";
    }
}
