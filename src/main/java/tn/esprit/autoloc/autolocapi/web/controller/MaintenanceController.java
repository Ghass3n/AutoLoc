package tn.esprit.autoloc.autolocapi.web.controller;

import tn.esprit.autoloc.autolocapi.service.IMaintenanceService;
import tn.esprit.autoloc.autolocapi.web.dto.MaintenanceRequest;
import tn.esprit.autoloc.autolocapi.web.dto.MaintenanceResponse;
import tn.esprit.autoloc.autolocapi.web.dto.VehiculeDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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

@Tag(name = "Maintenances", description = "Gestion des maintenances")
@RestController
@RequestMapping("/maintenances")
@RequiredArgsConstructor
public class MaintenanceController {

    private final IMaintenanceService maintenanceService;

    @Operation(summary = "Lister les maintenances")
    @ApiResponse(responseCode = "200", description = "Liste des maintenances")
    @GetMapping
    public List<MaintenanceResponse> findAll() {
        return maintenanceService.findAll();
    }

    @Operation(summary = "Consulter une Maintenance")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Maintenance trouve"),
            @ApiResponse(responseCode = "404", description = "Maintenance introuvable")
    })
    @GetMapping("/{id}")
    public MaintenanceResponse findById(@Parameter(description = "Identifiant") @PathVariable("id") Long id) {
        return maintenanceService.findById(id);
    }

    @Operation(summary = "Creer une Maintenance")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Maintenance cree"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "404", description = "Element lie introuvable"),
            @ApiResponse(responseCode = "409", description = "Contrainte d'integrite violee")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MaintenanceResponse create(@Valid @RequestBody MaintenanceRequest request) {
        return maintenanceService.create(request);
    }

    @Operation(summary = "Modifier une Maintenance")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Maintenance modifie"),
            @ApiResponse(responseCode = "400", description = "Donnees invalides"),
            @ApiResponse(responseCode = "404", description = "Maintenance ou element lie introuvable"),
            @ApiResponse(responseCode = "409", description = "Contrainte d'integrite violee")
    })
    @PutMapping("/{id}")
    public MaintenanceResponse update(@Parameter(description = "Identifiant") @PathVariable("id") Long id,
                                 @Valid @RequestBody MaintenanceRequest request) {
        return maintenanceService.update(id, request);
    }

    @Operation(summary = "Supprimer une Maintenance")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Maintenance supprime"),
            @ApiResponse(responseCode = "404", description = "Maintenance introuvable"),
            @ApiResponse(responseCode = "409", description = "Maintenance encore reference par un autre element")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant") @PathVariable("id") Long id) {
        maintenanceService.deleteById(id);
    }

    @Operation(summary = "Affecter une Maintenance à un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Maintenance affectée au véhicule"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Maintenance ou véhicule introuvable"),
            @ApiResponse(responseCode = "409", description = "Contrainte d'intégrité violée")
    })
    @PostMapping("/affecter-vehicule")
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO affecterMaintenanceAvehicule(@RequestParam String description,
                                                     @RequestParam String immatriculation) {
        return maintenanceService.affecterMaintenanceAvehicule(description, immatriculation);
    }
}