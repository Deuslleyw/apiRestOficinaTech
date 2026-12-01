package com.deusleyDev.apiOficina.service.impl;

import com.deusleyDev.apiOficina.Dto.cliente.ClienteRequest;
import com.deusleyDev.apiOficina.Dto.cliente.ClienteResponse;
import com.deusleyDev.apiOficina.exceptions.ClienteNotFoundException;
import com.deusleyDev.apiOficina.exceptions.DataIntegrityViolationException;
import com.deusleyDev.apiOficina.mapper.ClienteMapper;
import com.deusleyDev.apiOficina.repositories.ClienteRepository;
import com.deusleyDev.apiOficina.repositories.OrdemServicoRepository;
import com.deusleyDev.apiOficina.service.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

import static com.deusleyDev.apiOficina.util.NormalizarEmail.normalizarEmail;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {


    private final ClienteRepository clienteRepository;
    private  final ClienteMapper clienteMapper;
    private final OrdemServicoRepository ordemServicoRepository;


    @Override
    public ClienteResponse create(ClienteRequest clienteRequest) {

        var cliente = clienteMapper.toEntity(clienteRequest);
        cliente.setEmail(normalizarEmail(cliente.getEmail()));
        var clienteCreated = clienteRepository.save(cliente);
        var response = clienteMapper.toResponse(clienteCreated);

        return response;
    }

    @Override
    public List<ClienteResponse> findAll() {

        var list  = clienteRepository.findAll();
        var response =  list.stream().map(clienteMapper::toResponse).toList();

        return response;
    }

    @Override
    public ClienteResponse findById(Long id) {

        var cliente  = clienteRepository.findById(id)
                .orElseThrow(()-> new ClienteNotFoundException("Cliente não encontrado! "));
        return clienteMapper.toResponse(cliente);
    }

    @Override
    public ClienteResponse update(Long id, ClienteRequest clienteRequest) {
        var emailNormalizado = normalizarEmail(clienteRequest.email());
        var cliente  =  clienteRepository.findById(id)
                .orElseThrow(()-> new ClienteNotFoundException("Erro ao atualizar, cliente não encontrado!"));
        cliente.setNome(clienteRequest.nome());
        cliente.setTelefone(clienteRequest.telefone());
        cliente.setEmail( emailNormalizado);

        var clienteAtualizado = clienteRepository.save(cliente);

        return clienteMapper.toResponse(clienteAtualizado);
    }

    @Override
    public void delete(Long id) {
        var cliente  = clienteRepository.findById(id)
                .orElseThrow(()-> new ClienteNotFoundException("Erro ao deletar, Cliente não encontrado"));

        if (ordemServicoRepository.existsByClienteId(id)) {
            throw new DataIntegrityViolationException(
                    "Cliente possui ordens de serviço vinculadas e não pode ser excluído.");
        }
        clienteRepository.delete(cliente);

    }

}
