package tn.esprit.autoloc.autolocapi.service;

import tn.esprit.autoloc.autolocapi.web.dto.ClientRequest;
import tn.esprit.autoloc.autolocapi.web.dto.ClientReservationCountDTO;
import tn.esprit.autoloc.autolocapi.web.dto.ClientResponse;
import java.util.List;

public interface IClientService {
    ClientResponse create(ClientRequest request);

    ClientResponse findById(Long id);

    List<ClientResponse> findAll();

    ClientResponse update(Long id, ClientRequest request);

    void deleteById(Long id);

    List<ClientReservationCountDTO> findTop5ClientsByNombreReservations();
}
