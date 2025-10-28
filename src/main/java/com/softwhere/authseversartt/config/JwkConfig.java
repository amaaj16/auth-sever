package com.softwhere.authseversartt.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import com.softwhere.authseversartt.properties.JwkProperties;
import com.softwhere.authseversartt.services.OidcUserInfoService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.stream.Collectors;

@Configuration
public class JwkConfig {


        @Bean
        @Profile({"local","dev","qas"})
        public JWKSource<SecurityContext> jwkSource(JwkProperties.Jwk jwk) throws Exception {
            RSAPublicKey publicKey = loadPublicKeyFromPem(jwk.publicPem());
            RSAPrivateKey privateKey = loadPrivateKeyFromPem(jwk.privatePem());

            RSAKey rsaJwk = new RSAKey.Builder(publicKey)
                    .privateKey(privateKey)
                    .keyID(jwk.keyId())
                    .build();

            return new ImmutableJWKSet<>(new JWKSet(rsaJwk));
        }
    @Bean
    @Profile("prod")
    public JWKSource<SecurityContext> jwkSourceFromDir(
            JwkProperties.Jwk jwk) throws Exception {

        // Convención: archivos *.priv.pem (PKCS#8). El kid = nombre de archivo sin extensión.
        // Para cada privada, si existe <kid>.pub.pem se usa; si no, se deriva la pública.
        var dir = java.nio.file.Path.of(jwk.dirPath());
        var builder = new java.util.ArrayList<RSAKey>();

        try (var stream = java.nio.file.Files.list(dir)) {
            for (var path : (Iterable<java.nio.file.Path>) stream::iterator) {
                String fn = path.getFileName().toString();
                if (!fn.endsWith(".priv.pem")) continue;
                String kid = fn.replace(".priv.pem", "");
                var privRes = new FileSystemResource(path.toFile());
                RSAPrivateKey priv = loadPrivateKeyFromPem(privRes);

                RSAPublicKey pub;
                var pubPath = dir.resolve(kid + ".pub.pem").toFile();
                if (pubPath.exists()) {
                    pub = loadPublicKeyFromPem(new FileSystemResource(pubPath));
                } else {
                    // Derivar pública desde privada si es RSAPrivateCrtKey
                    var kf = KeyFactory.getInstance("RSA");
                    var crt = (java.security.interfaces.RSAPrivateCrtKey) priv;
                    var spec = new java.security.spec.RSAPublicKeySpec(crt.getModulus(), crt.getPublicExponent());
                    pub = (RSAPublicKey) kf.generatePublic(spec);
                }

                builder.add(new RSAKey.Builder(pub).privateKey(priv).keyID(kid).build());
            }
        }

        return new ImmutableJWKSet<>(new JWKSet(builder.stream().collect(Collectors.toUnmodifiableList())));
    }

        public static RSAPublicKey loadPublicKeyFromPem(Resource pemResource) throws Exception {
            String pem = readPem(pemResource);
            String base64 = stripPemHeaders(pem, "PUBLIC KEY");
            byte[] der = Base64.getMimeDecoder().decode(base64);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(der);
            return (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(spec);
        }

        public static RSAPrivateKey loadPrivateKeyFromPem(Resource pemResource) throws Exception {
            String pem = readPem(pemResource);
            String base64 = stripPemHeaders(pem, "PRIVATE KEY"); // Debe ser PKCS#8
            byte[] der = Base64.getMimeDecoder().decode(base64);
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(der);
            return (RSAPrivateKey) KeyFactory.getInstance("RSA").generatePrivate(spec);
        }

        private static String readPem(Resource resource) throws Exception {
            try (var br = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line).append('\n');
                return sb.toString();
            }
        }

        private static String stripPemHeaders(String pem, String type) {
            String header = "-----BEGIN " + type + "-----";
            String footer = "-----END " + type + "-----";
            String content = pem.replace(header, "").replace(footer, "");
            return content.replaceAll("\\s", "");
        }



    @Bean
    public OAuth2TokenCustomizer<JwtEncodingContext> tokenCustomizer(OidcUserInfoService oidcUserInfoService) {
        return (context) -> {
            if (OidcParameterNames.ID_TOKEN.equals(context.getTokenType().getValue())) {
                OidcUserInfo userInfo = oidcUserInfoService.loadUser(
                        context.getPrincipal().getName());
                context.getClaims().claims(claims ->
                        claims.putAll(userInfo.getClaims()));
            }
        };
    }

    @Bean
    public JwtEncoder jwtEncoder(JWKSource<SecurityContext>  jwkSource) {
        return new NimbusJwtEncoder(jwkSource);
    }
}
