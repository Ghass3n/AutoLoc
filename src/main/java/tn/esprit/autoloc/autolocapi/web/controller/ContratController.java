package tn.esprit.autoloc.autolocapi.web.controller;

import tn.esprit.autoloc.autolocapi.service.IContratService;
import tn.esprit.autoloc.autolocapi.web.dto.ContratRequest;
import tn.esprit.autoloc.autolocapi.web.dto.ContratResponse;
import tn.esprit.autoloc.autolocapi.web.dto.ContratDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Contrats", description = "Gestion des contrats de location (avec leurs paiements)")
@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
public class ContratController {

    private final IContratService contratService;

    @Operation(summary = "Lister les contrats")
    @ApiResponse(responseCode = "200", description = "Liste des contrats")
    @GetMapping
    public List<ContratResponse> findAll() {
        return contratService.findAll();
    }

    @GetMapping("/client")
    public List<ContratResponse> findContratsByClient(@RequestParam String nom, @RequestParam String prenom) {
        return contratService.findContratsByClient(nom, prenom);
    }

    @GetMapping("/echeance")
    public List<ContratResponse> findContratsEcheanceSousNHeures(@RequestParam int heures) {
        return contratService.findContratsEcheanceSousNHeures(heures);
    }

    @Operation(summary = "Consulter un Contrat")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contrat trouve"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    })
    @GetMapping("/{id}")
    public ContratResponse findById(@Parameter(description = "Identifiant") @PathVariable("id") Long id) {
        return contratService.findById(id);
    }

    @Operation(summary = "Creer un Contrat")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Contrat cree"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "404", description = "Element lie introuvable"),
            @ApiResponse(responseCode = "409", description = "Contrainte d'integrite violee")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratResponse create(@Valid @RequestBody ContratRequest request) {
        return contratService.create(request);
    }

    @Operation(summary = "Modifier un Contrat")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contrat modifie"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "404", description = "Contrat ou element lie introuvable"),
            @ApiResponse(responseCode = "409", description = "Contrainte d'integrite violee")
    })
    @PutMapping("/{id}")
    public ContratResponse update(@Parameter(description = "Identifiant") @PathVariable("id") Long id,
                                 @Valid @RequestBody ContratRequest request) {
        return contratService.update(id, request);
    }

    @Operation(summary = "Supprimer un Contrat")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Contrat supprime"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable"),
            @ApiResponse(responseCode = "409", description = "Contrat encore reference par un autre element")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant") @PathVariable("id") Long id) {
        contratService.deleteById(id);
    }

    @Operation(summary = "Affecter un Contrat à une Réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Contrat affecté à la réservation"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Élément lié introuvable"),
            @ApiResponse(responseCode = "409", description = "Contrainte d'intégrité violée")
    })
    @PostMapping("/affecter-reservation")
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDTO affecterContratAReservation(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }
}