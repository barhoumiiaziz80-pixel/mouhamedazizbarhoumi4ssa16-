package tn.esprit.nomprenomclasse3.Services.Implimentations;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.nomprenomclasse3.Repository.IPaiementRepository;
import tn.esprit.nomprenomclasse3.Services.IPaiementService;
import tn.esprit.nomprenomclasse3.exception.ResourceNotFoundException;
import tn.esprit.nomprenomclasse3.web.dto.PaiementDTO;
import tn.esprit.nomprenomclasse3.web.mapper.PaiementMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaiementService implements IPaiementService {
    private final IPaiementRepository paiementRepository;
    private final PaiementMapper paiementMapper;

    @Override
    @Transactional(readOnly = true)
    public PaiementDTO getPaiement(Long id) {
        return paiementMapper.toDto(paiementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement", id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaiementDTO> findAll() {
        return paiementMapper.toDtoList(paiementRepository.findAll());
    }
}
