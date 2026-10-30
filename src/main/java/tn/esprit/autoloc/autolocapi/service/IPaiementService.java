package tn.esprit.autoloc.autolocapi.service;

import tn.esprit.autoloc.autolocapi.web.dto.PaiementResponse;
import java.util.List;

public interface IPaiementService {
    PaiementResponse findById(Long id);

    List<PaiementResponse> findAll();
}
