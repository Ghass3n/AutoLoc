package tn.esprit.autoloc.autolocapi.service;

import tn.esprit.autoloc.autolocapi.domain.Equipement;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.mapper.EquipementMapper;
import tn.esprit.autoloc.autolocapi.repository.IEquipementRepository;
import tn.esprit.autoloc.autolocapi.web.dto.EquipementRequest;
import tn.esprit.autoloc.autolocapi.web.dto.EquipementResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EquipementServiceImpl implements IEquipementService {

    private final IEquipementRepository equipementRepository;
    private final EquipementMapper equipementMapper;

    @Override
    @Transactional
    public EquipementResponse create(EquipementRequest request) {
        Equipement entite = equipementMapper.toEntity(request);
        return equipementMapper.toResponse(equipementRepository.saveAndFlush(entite));
    }

    @Override
    public EquipementResponse findById(Long id) {
        return equipementMapper.toResponse(getOrThrow(id));
    }

    @Override
    public List<EquipementResponse> findAll() {
        return equipementRepository.findAll().stream()
                .map(equipementMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public EquipementResponse update(Long id, EquipementRequest request) {
        Equipement existant = getOrThrow(id);
        equipementMapper.updateEntity(request, existant);
        return equipementMapper.toResponse(equipementRepository.saveAndFlush(existant));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!equipementRepository.existsById(id)) {
            throw new ResourceNotFoundException("Equipement", id);
        }
        equipementRepository.deleteById(id);
        equipementRepository.flush();
    }

    private Equipement getOrThrow(Long id) {
        return equipementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", id));
    }
}
