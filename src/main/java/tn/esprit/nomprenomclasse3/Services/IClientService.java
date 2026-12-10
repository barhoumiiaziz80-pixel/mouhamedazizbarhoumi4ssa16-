package tn.esprit.nomprenomclasse3.Services;

import tn.esprit.nomprenomclasse3.web.dto.ClientDTO;

import java.util.List;

public interface IClientService {
    ClientDTO addClient(ClientDTO dto);
    ClientDTO updateClient(Long id, ClientDTO dto);
    void deleteClient(Long id);
    ClientDTO getClient(Long id);
    List<ClientDTO> findAll();
}
