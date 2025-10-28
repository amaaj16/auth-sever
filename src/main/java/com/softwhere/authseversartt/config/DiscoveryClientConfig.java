package com.softwhere.authseversartt.config;

import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile({"dev", "qas"})
@EnableDiscoveryClient
public class DiscoveryClientConfig {
}
