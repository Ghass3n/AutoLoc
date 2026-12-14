package tn.esprit.autoloc.autolocapi.service;

import tn.esprit.autoloc.autolocapi.domain.Agence;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.mapper.AgenceMapper;
import tn.esprit.autoloc.autolocapi.repository.IAgenceRepository;
import tn.esprit.autoloc.autolocapi.web.dto.AgenceRequest;
import tn.esprit.autoloc.autolocapi.web.dto.AgenceRevenueDTO;
import tn.esprit.autoloc.autolocapi.web.dto.AgenceResponse;

import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;
    private final AgenceMapper agenceMapper;

    @Override
    @Transactional
    public AgenceResponse create(AgenceRequest request) {
        Agence entite = agenceMapper.toEntity(request);
        return agenceMapper.toResponse(agenceRepository.saveAndFlush(entite));
    }

    @Override
    public AgenceResponse findById(Long id) {
        return agenceMapper.toResponse(getOrThrow(id));
    }

    @Override
    public List<AgenceResponse> findAll() {
        return agenceRepository.findAll().stream()
                .map(agenceMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public AgenceResponse update(Long id, AgenceRequest request) {
        Agence existant = getOrThrow(id);
        agenceMapper.updateEntity(request, existant);
        return agenceMapper.toResponse(agenceRepository.saveAndFlush(existant));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!agenceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Agence", id);
        }
        agenceRepository.deleteById(id);
        agenceRepository.flush();
    }

    @Override
    public List<AgenceResponse> findAgencesByMontantContratSup(BigDecimal montant) {
        return agenceRepository.findAgencesByContratMontantTotalGreaterThan(montant).stream()
                .map(agenceMapper::toResponse)
                .toList();
    }

    @Override
    public List<AgenceRevenueDTO> findChiffreAffairesParAgence() {
        return agenceRepository.findChiffreAffairesParAgence();
    }

    private Agence getOrThrow(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }
}
