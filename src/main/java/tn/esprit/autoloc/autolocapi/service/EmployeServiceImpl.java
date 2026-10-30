package tn.esprit.autoloc.autolocapi.service;

import tn.esprit.autoloc.autolocapi.domain.Employe;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.mapper.EmployeMapper;
import tn.esprit.autoloc.autolocapi.repository.IEmployeRepository;
import tn.esprit.autoloc.autolocapi.web.dto.EmployeRequest;
import tn.esprit.autoloc.autolocapi.web.dto.EmployeResponse;
import tn.esprit.autoloc.autolocapi.domain.Agence;
import tn.esprit.autoloc.autolocapi.repository.IAgenceRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeServiceImpl implements IEmployeService {

    private final IEmployeRepository employeRepository;
    private final IAgenceRepository agenceRepository;
    private final EmployeMapper employeMapper;

    @Override
    @Transactional
    public EmployeResponse create(EmployeRequest request) {
        Employe entite = employeMapper.toEntity(request, findAgence(request.agenceId()));
        return employeMapper.toResponse(employeRepository.saveAndFlush(entite));
    }

    @Override
    public EmployeResponse findById(Long id) {
        return employeMapper.toResponse(getOrThrow(id));
    }

    @Override
    public List<EmployeResponse> findAll() {
        return employeRepository.findAll().stream()
                .map(employeMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public EmployeResponse update(Long id, EmployeRequest request) {
        Employe existant = getOrThrow(id);
        employeMapper.updateEntity(request, existant, findAgence(request.agenceId()));
        return employeMapper.toResponse(employeRepository.saveAndFlush(existant));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!employeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employe", id);
        }
        employeRepository.deleteById(id);
        employeRepository.flush();
    }

    private Employe getOrThrow(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", id));
    }

    private Agence findAgence(Long agenceId) {
        if (agenceId == null) {
            return null;
        }
        return agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", agenceId));
    }}
