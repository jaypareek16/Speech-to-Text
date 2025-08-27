package com.example.ollamaexample.Config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.vosk.Model;

import java.io.IOException;

@Configuration
public class Config {

    @Bean
    public Model voskModel() throws IOException {
        return new Model("/app/vosk-model");
    }

}
