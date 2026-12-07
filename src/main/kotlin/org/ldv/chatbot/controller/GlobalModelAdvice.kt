package org.ldv.chatbot.controller

import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ModelAttribute

@ControllerAdvice
class GlobalModelAdvice {

    // Disponible dans toutes les vues Thymeleaf : ${estAdmin}
    @ModelAttribute("estAdmin")
    fun estAdmin(authentication: Authentication?): Boolean =
        authentication?.authorities?.any { it.authority == "ROLE_ADMIN" } == true
}