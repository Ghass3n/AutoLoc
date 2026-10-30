package tn.esprit.autoloc.autolocapi.service;

import tn.esprit.autoloc.autolocapi.web.dto.AgenceRequest;
import tn.esprit.autoloc.autolocapi.web.dto.AgenceResponse;
import java.util.List;

public interface IAgenceService {
    AgenceResponse create(AgenceRequest request);

    AgenceResponse findById(Long id);

    List<AgenceResponse> findAll();

    AgenceResponse update(Long id, AgenceRequest request);

    void deleteById(Long id);
}
