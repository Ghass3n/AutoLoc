package tn.esprit.autoloc.autolocapi.web.controller;

import tn.esprit.autoloc.autolocapi.service.IAgenceService;
import tn.esprit.autoloc.autolocapi.web.dto.AgenceRequest;
import tn.esprit.autoloc.autolocapi.web.dto.AgenceRevenueDTO;
import tn.esprit.autoloc.autolocapi.web.dto.AgenceResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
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

@Tag(name = "Agences", description = "Gestion des agences")
@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
public class AgenceController {

    private final IAgenceService agenceService;

    @Operation(summary = "Lister les agences")
    @ApiResponse(responseCode = "200", description = "Liste des agences")
    @GetMapping
    public List<AgenceResponse> findAll() {
        return agenceService.findAll();
    }

    @GetMapping("/contrats/montant-superieur")
    public List<AgenceResponse> findAgencesByMontantContratSup(@RequestParam BigDecimal montant) {
        return agenceService.findAgencesByMontantContratSup(montant);
    }

    @GetMapping("/chiffre-affaires")
    public List<AgenceRevenueDTO> findChiffreAffairesParAgence() {
        return agenceService.findChiffreAffairesParAgence();
    }

    @Operation(summary = "Consulter une Agence")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Agence trouve"),
            @ApiResponse(responseCode = "404", description = "Agence introuvable")
    })
    @GetMapping("/{id}")
    public AgenceResponse findById(@Parameter(description = "Identifiant") @PathVariable("id") Long id) {
        return agenceService.findById(id);
    }

    @Operation(summary = "Creer une Agence")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Agence cree"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "404", description = "Element lie introuvable"),
            @ApiResponse(responseCode = "409", description = "Contrainte d'integrite violee")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgenceResponse create(@Valid @RequestBody AgenceRequest request) {
        return agenceService.create(request);
    }

    @Operation(summary = "Modifier une Agence")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Agence modifie"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "404", description = "Agence ou element lie introuvable"),
            @ApiResponse(responseCode = "409", description = "Contrainte d'integrite violee")
    })
    @PutMapping("/{id}")
    public AgenceResponse update(@Parameter(description = "Identifiant") @PathVariable("id") Long id,
                                 @Valid @RequestBody AgenceRequest request) {
        return agenceService.update(id, request);
    }

    @Operation(summary = "Supprimer une Agence")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Agence supprime"),
            @ApiResponse(responseCode = "404", description = "Agence introuvable"),
            @ApiResponse(responseCode = "409", description = "Agence encore reference par un autre element")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant") @PathVariable("id") Long id) {
        agenceService.deleteById(id);
    }
}
