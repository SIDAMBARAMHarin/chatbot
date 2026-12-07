
package org.ldv.chatbot.controller.admin

import org.ldv.chatbot.model.dao.ModeleIADAO
import org.ldv.chatbot.model.dao.FournisseurIADAO
import org.ldv.chatbot.model.dao.ConversationDAO
import org.ldv.chatbot.model.entity.ModeleIA
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.mvc.support.RedirectAttributes
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import org.springframework.dao.DataIntegrityViolationException

@Controller
@RequestMapping("/admin/modeles-ia")
class AdminModeleIAController(
    private val modeleIADAO: ModeleIADAO,
    private val fournisseurIADAO: FournisseurIADAO,
    private val conversationDAO: ConversationDAO
) {

    // Afficher la liste des modèles IA
    @GetMapping
    fun index(model: Model): String {
        model.addAttribute("modelesIA", modeleIADAO.findAll())
        return "admin/modeleIA/index"
    }

    // Afficher le formulaire de création
    @GetMapping("/create")
    fun create(model: Model): String {
        model.addAttribute("fournisseurs", fournisseurIADAO.findAll())
        return "admin/modeleIA/create"
    }
    @GetMapping("/{id}")
    fun show(@PathVariable id: Long, model: Model): String {
        val modeleIA = modeleIADAO.findById(id)
            .orElseThrow {
                ResponseStatusException(HttpStatus.NOT_FOUND, "Modèle IA introuvable")
            }

        model.addAttribute("modeleIA", modeleIA)

        return "admin/modeleIA/show"
    }
    // Afficher le formulaire de modification
    @GetMapping("/{id}/edit")
    fun edit(@PathVariable id: Long, model: Model): String {
        val modeleIA = modeleIADAO.findById(id)
            .orElseThrow {
                ResponseStatusException(HttpStatus.NOT_FOUND, "Modèle IA introuvable")
            }

        model.addAttribute("modeleIA", modeleIA)
        model.addAttribute("fournisseurs", fournisseurIADAO.findAll())

        return "admin/modeleIA/edit"
    }

    // Enregistrer un nouveau modèle IA
    @PostMapping
    fun store(
        @RequestParam nom: String,
        @RequestParam fournisseurIAId: Long,
        @RequestParam urlAPI: String,
        @RequestParam(required = false, defaultValue = "") description: String,
        @RequestParam(required = false, defaultValue = "") logo: String,
        @RequestParam(required = false, defaultValue = "") identifiantAPI: String,
        redirectAttributes: RedirectAttributes
    ): String {

        if (nom.isBlank()) {
            redirectAttributes.addFlashAttribute("erreur", "Le nom du modèle est obligatoire.")
            return "redirect:/admin/modeles-ia/create"
        }

        if (!urlAPI.startsWith("https://") && !urlAPI.startsWith("http://")) {
            redirectAttributes.addFlashAttribute("erreur", "L'URL de l'API doit être valide.")
            return "redirect:/admin/modeles-ia/create"
        }

        val fournisseur = fournisseurIADAO.findById(fournisseurIAId)
            .orElseThrow {
                ResponseStatusException(HttpStatus.NOT_FOUND, "Fournisseur introuvable")
            }

        // Créer le modèle IA
        val modeleIA = ModeleIA(
            nom = nom,
            identifiantAPI = identifiantAPI,
            urlAPI = urlAPI,
            description = description,
            logo = logo,
            fournisseurIA = fournisseur
        )

        modeleIADAO.save(modeleIA)

        redirectAttributes.addFlashAttribute("succes", "Le modèle IA a bien été ajouté.")

        return "redirect:/admin/modeles-ia"
    }
    // Enregistrer les modifications d'un modèle IA
    @PostMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @RequestParam nom: String,
        @RequestParam fournisseurIAId: Long,
        @RequestParam urlAPI: String,
        @RequestParam(required = false, defaultValue = "") description: String,
        @RequestParam(required = false, defaultValue = "") logo: String,
        @RequestParam(required = false, defaultValue = "") identifiantAPI: String,
        redirectAttributes: RedirectAttributes
    ): String {

        val modeleIA = modeleIADAO.findById(id)
            .orElseThrow {
                ResponseStatusException(HttpStatus.NOT_FOUND, "Modèle IA introuvable")
            }

        if (nom.isBlank()) {
            redirectAttributes.addFlashAttribute("erreur", "Le nom du modèle est obligatoire.")
            return "redirect:/admin/modeles-ia/$id/edit"
        }

        if (!urlAPI.startsWith("https://") && !urlAPI.startsWith("http://")) {
            redirectAttributes.addFlashAttribute("erreur", "L'URL de l'API doit être valide.")
            return "redirect:/admin/modeles-ia/$id/edit"
        }

        val fournisseur = fournisseurIADAO.findById(fournisseurIAId)
            .orElseThrow {
                ResponseStatusException(HttpStatus.NOT_FOUND, "Fournisseur introuvable")
            }

        modeleIA.nom = nom
        modeleIA.identifiantAPI = identifiantAPI
        modeleIA.urlAPI = urlAPI
        modeleIA.description = description
        modeleIA.logo = logo
        modeleIA.fournisseurIA = fournisseur

        modeleIADAO.save(modeleIA)

        redirectAttributes.addFlashAttribute("succes", "Le modèle IA a bien été modifié.")

        return "redirect:/admin/modeles-ia"
    }
    @DeleteMapping("/{id}")
    fun destroy(
        @PathVariable id: Long,
        redirectAttributes: RedirectAttributes
    ): String {

        val modeleIA = modeleIADAO.findById(id)
            .orElseThrow {
                ResponseStatusException(HttpStatus.NOT_FOUND, "Modèle IA introuvable")
            }

        if (conversationDAO.existsByModeleIA(modeleIA)) {
            redirectAttributes.addFlashAttribute(
                "erreur",
                "Ce modèle IA est utilisé dans une conversation et ne peut pas être supprimé."
            )
            return "redirect:/admin/modeles-ia"
        }

        try {
            modeleIADAO.delete(modeleIA)
            redirectAttributes.addFlashAttribute(
                "succes",
                "Le modèle IA a bien été supprimé."
            )
        } catch (exception: DataIntegrityViolationException) {
            redirectAttributes.addFlashAttribute(
                "erreur",
                "Impossible de supprimer ce modèle IA."
            )
        }

        return "redirect:/admin/modeles-ia"
    }
}
