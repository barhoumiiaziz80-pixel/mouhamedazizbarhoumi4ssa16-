package tn.esprit.nomprenomclasse3.Services.Implimentations;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.nomprenomclasse3.Domain.Client;
import tn.esprit.nomprenomclasse3.Repository.IClientRepository;
import tn.esprit.nomprenomclasse3.Services.IClientService;
import tn.esprit.nomprenomclasse3.exception.BusinessRuleException;
import tn.esprit.nomprenomclasse3.exception.ResourceNotFoundException;
import tn.esprit.nomprenomclasse3.web.dto.ClientDTO;
import tn.esprit.nomprenomclasse3.web.mapper.ClientMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientService implements IClientService {
    private final IClientRepository clientRepository;
    private final ClientMapper clientMapper;

    @Override
    @Transactional
    public ClientDTO addClient(ClientDTO dto) {
        Client client = clientMapper.toEntity(dto);
        client.setIdClient(0);                    // toujours une création
        return clientMapper.toDto(clientRepository.save(client));
    }

    @Override
    @Transactional
    public ClientDTO updateClient(Long id, ClientDTO dto) {
        Client client = findClient(id);
        clientMapper.updateEntity(dto, client);
        return clientMapper.toDto(client);
    }

    @Override
    @Transactional
    public void deleteClient(Long id) {
        Client client = findClient(id);
        if ((client.getReservations() != null && !client.getReservations().isEmpty())
                || (client.getContrats() != null && !client.getContrats().isEmpty())) {
            throw new BusinessRuleException("Le client " + id
                    + " a des réservations ou des contrats : suppression impossible");
        }
        clientRepository.delete(client);
    }

    @Override
    @Transactional(readOnly = true)
    public ClientDTO getClient(Long id) {
        return clientMapper.toDto(findClient(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientDTO> findAll() {
        return clientMapper.toDtoList(clientRepository.findAll());
    }

    private Client findClient(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
    }
}
