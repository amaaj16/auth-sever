package com.softwhere.authseversartt.repsitories;

import com.softwhere.authseversartt.documents.RegisteredClientDoc;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RegisteredClientMongoRepository extends MongoRepository<RegisteredClientDoc, String>{
    RegisteredClientDoc findByClientId(String clientId);
}
