package com.softwhere.authseversartt.repsitories;

import com.softwhere.authseversartt.documents.OAuth2AuthorizationDoc;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface OAuth2AuthorizationRepository extends MongoRepository<OAuth2AuthorizationDoc, String> {
}
