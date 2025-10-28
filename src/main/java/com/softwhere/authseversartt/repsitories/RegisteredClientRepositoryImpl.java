package com.softwhere.authseversartt.repsitories;

import com.softwhere.authseversartt.documents.RegisteredClientDoc;
import com.softwhere.authseversartt.utils.converters.RegisteredClientConverter;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class RegisteredClientRepositoryImpl implements RegisteredClientRepository {

    private final RegisteredClientMongoRepository repo;

    public RegisteredClientRepositoryImpl(RegisteredClientMongoRepository repo) {
        this.repo = repo;
    }

    public void save(RegisteredClient registeredClient) {
        RegisteredClientDoc e = RegisteredClientConverter.fromRegisteredClient(registeredClient);
        if (e.getId() == null) e.setId(UUID.randomUUID().toString());
        repo.save(e);
    }

    public RegisteredClient findById(String id) {
        RegisteredClientDoc e = repo.findById(id).orElse(null);
        return e==null?null:RegisteredClientConverter.toRegisteredClient(e);
    }

    public RegisteredClient findByClientId(String clientId) {
        RegisteredClientDoc e = repo.findByClientId(clientId);
        return e==null?null:RegisteredClientConverter.toRegisteredClient(e);
    }
}
