package com.example.microFin.services.impl;

import com.example.microFin.dto.request.ClientRequest;
import com.example.microFin.dto.response.Responses.ClientResponse;
import com.example.microFin.entity.Client;
import com.example.microFin.exception.BusinessException;
import com.example.microFin.repositories.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;

    @Transactional
    public ClientResponse create(ClientRequest.Create request) {
        if (clientRepository.existsByNationalId(request.nationalId())) {
            throw BusinessException.conflict("National ID already registered");
        }
        if (clientRepository.existsByPhone(request.phone())) {
            throw BusinessException.conflict("Phone number already registered");
        }
        Client client = Client.builder()
                .clientCode(generateClientCode())
                .firstName(request.firstName())
                .lastName(request.lastName())
                .nationalId(request.nationalId())
                .phone(request.phone())
                .email(request.email())
                .address(request.address())
                .dateOfBirth(request.dateOfBirth())
                .build();
        return toResponse(clientRepository.save(client));
    }

    @Transactional
    public ClientResponse update(Long id, ClientRequest.Update request) {
        Client client = findById(id);
        if (request.firstName() != null) client.setFirstName(request.firstName());
        if (request.lastName() != null) client.setLastName(request.lastName());
        if (request.phone() != null) client.setPhone(request.phone());
        if (request.email() != null) client.setEmail(request.email());
        if (request.address() != null) client.setAddress(request.address());
        if (request.status() != null) client.setStatus(request.status());
        return toResponse(clientRepository.save(client));
    }

    public ClientResponse getById(Long id) {
        return toResponse(findById(id));
    }

    public ClientResponse getByCode(String code) {
        return clientRepository.findByClientCode(code)
                .map(this::toResponse)
                .orElseThrow(() -> BusinessException.notFound("Client not found: " + code));
    }

    public Page<ClientResponse> getAll(Pageable pageable) {
        return clientRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional
    public void delete(Long id) {
        if (!clientRepository.existsById(id)) {
            throw BusinessException.notFound("Client not found");
        }
        clientRepository.deleteById(id);
    }

    Client findById(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("Client not found: " + id));
    }

    private String generateClientCode() {
        return "CLT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public ClientResponse toResponse(Client c) {
        return new ClientResponse(c.getId(), c.getClientCode(), c.getFirstName(),
                c.getLastName(), c.getNationalId(), c.getPhone(), c.getEmail(),
                c.getAddress(), c.getDateOfBirth(), c.getStatus(), c.getCreatedAt());
    }
}
