package com.softwhere.authseversartt.utils.init;



import com.softwhere.authseversartt.documents.RegisteredClientDoc;
import com.softwhere.authseversartt.documents.UserDoc;
import com.softwhere.authseversartt.repsitories.RegisteredClientMongoRepository;
import com.softwhere.authseversartt.repsitories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seed(RegisteredClientMongoRepository clientRepo, UserRepository userRepo) {
        return args -> {
            BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

            if (userRepo.findByUsername("alejandro") == null) {
                UserDoc u = new UserDoc();
                u.setUsername("alejandro");
                u.setPswMd5(bcrypt.encode("changeme"));
                u.setRol(new UserDoc.Rol("ROLE_USER"));
                userRepo.save(u);
            }

            if (clientRepo.findByClientId("react-client") == null) {
                RegisteredClientDoc spa = new RegisteredClientDoc();
                spa.setClientId("react-client");
                spa.setRedirectUris(Set.of("http://localhost:3000/callback"));
                spa.setScopes(Set.of("openid","profile","read"));
                clientRepo.save(spa);
            }

            if (clientRepo.findByClientId("monolith-client") == null) {
                RegisteredClientDoc monolith = new RegisteredClientDoc();
                monolith.setClientId("monolith-client");
                monolith.setClientSecret(bcrypt.encode("monolith-secret"));
                monolith.setRedirectUris(Set.of("https://monolith.local/login/oauth2/code/monolith"));
                monolith.setScopes(Set.of("openid","profile","read","write"));
                clientRepo.save(monolith);
            }

            if (clientRepo.findByClientId("service-a") == null) {
                RegisteredClientDoc svc = new RegisteredClientDoc();
                svc.setClientId("service-a");
                svc.setClientSecret(bcrypt.encode("svc-secret"));
                svc.setScopes(Set.of("service.read"));
                clientRepo.save(svc);
            }
        };
    }
}
