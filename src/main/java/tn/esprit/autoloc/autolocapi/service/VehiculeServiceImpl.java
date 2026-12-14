package tn.esprit.autoloc.autolocapi.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.autolocapi.domain.Agence;
import tn.esprit.autoloc.autolocapi.domain.CategorieVehicule;
import tn.esprit.autoloc.autolocapi.domain.Equipement;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.mapper.VehiculeMapper;
import tn.esprit.autoloc.autolocapi.repository.IAgenceRepository;
import tn.esprit.autoloc.autolocapi.repository.IEquipementRepository;
import tn.esprit.autoloc.autolocapi.repository.IVehiculeRepository;
import tn.esprit.autoloc.autolocapi.web.dto.EquipementResponse;
import tn.esprit.autoloc.autolocapi.web.dto.VehiculeDTO;
import tn.esprit.autoloc.autolocapi.web.dto.VehiculeRequest;
import tn.esprit.autoloc.autolocapi.web.dto.VehiculeResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    @Transactional
    public VehiculeResponse create(VehiculeRequest request) {
        Vehicule entite = vehiculeMapper.toEntity(
                request, findAgence(request.agenceId()), findEquipements(request.equipementIds()));
        return vehiculeMapper.toResponse(vehiculeRepository.saveAndFlush(entite));
    }

    @Override
    public VehiculeResponse findById(Long id) {
        return vehiculeMapper.toResponse(getOrThrow(id));
    }

    @Override
    public List<VehiculeResponse> findAll() {
        return vehiculeRepository.findAll().stream()
                .map(vehiculeMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public VehiculeResponse update(Long id, VehiculeRequest request) {
        Vehicule existant = getOrThrow(id);
        vehiculeMapper.updateEntity(
                request, existant, findAgence(request.agenceId()), findEquipements(request.equipementIds()));
        return vehiculeMapper.toResponse(vehiculeRepository.saveAndFlush(existant));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule", id);
        }
        vehiculeRepository.deleteById(id);
        vehiculeRepository.flush();
    }

    @Override
    @Transactional
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", idVehicule));
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));
        if (!vehicule.getEquipements().contains(equipement)) {
            vehicule.getEquipements().add(equipement);
        }
        Vehicule saved = vehiculeRepository.saveAndFlush(vehicule);
        List<EquipementResponse> equipements = saved.getEquipements().stream()
                .map(e -> new EquipementResponse(e.getIdEquipement(), e.getLibelle()))
                .toList();
        return new VehiculeDTO(saved.getIdVehicule(), saved.getImmatriculation(), saved.getMarque(),
                saved.getModele(), saved.getCategorie(), saved.getTarifJournalier(), saved.getStatut(),
                saved.getAgence() == null ? null : saved.getAgence().getIdAgence(), equipements);
    }

    @Override
    public List<VehiculeResponse> findVehiculesDisponibles(String ville, CategorieVehicule categorie,
                                                           LocalDate dateDebut, LocalDate dateFin) {
        return vehiculeRepository.findVehiculesDisponibles(ville, categorie, dateDebut, dateFin).stream()
                .map(vehiculeMapper::toResponse)
                .toList();
    }

    private Vehicule getOrThrow(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }

    private Agence findAgence(Long agenceId) {
        if (agenceId == null) {
            return null;
        }
        return agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", agenceId));
    }
    /** Renvoie null si aucune liste n'est fournie (la liste existante est alors conservee). */
    private List<Equipement> findEquipements(List<Long> ids) {
        if (ids == null) {
            return null;
        }
        List<Long> distincts = ids.stream().distinct().toList();
        List<Equipement> trouves = equipementRepository.findAllById(distincts);
        if (trouves.size() != distincts.size()) {
            Set<Long> idsTrouves = trouves.stream()
                    .map(Equipement::getIdEquipement)
                    .collect(Collectors.toSet());
            Long manquant = distincts.stream()
                    .filter(id -> !idsTrouves.contains(id))
                    .findFirst()
                    .orElseThrow();
            throw new ResourceNotFoundException("Equipement", manquant);
        }
        return trouves;
    }
}
