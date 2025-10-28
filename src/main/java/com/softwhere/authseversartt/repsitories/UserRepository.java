package com.softwhere.authseversartt.repsitories;

import com.softwhere.authseversartt.documents.UserDoc;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<UserDoc, String> {
    UserDoc findByUsername(String username);
}
