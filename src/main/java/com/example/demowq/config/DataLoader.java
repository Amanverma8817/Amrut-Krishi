package com.example.demowq.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.demowq.model.Animal;
import com.example.demowq.repository.AnimalRepository;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner loadSampleAnimals(AnimalRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            repo.save(make("मुर्रा भैंस", "भैंस", "मुर्रा", 85000, "भोपाल"));
            repo.save(make("गिर गाय", "गाय", "गिर", 60000, "सीहोर"));
            repo.save(make("सिरोही बकरी", "बकरी", "सिरोही", 12000, "रायसेन"));
        };
    }

    private Animal make(String name, String category, String breed, int price, String location) {
        Animal a = new Animal();
        a.setName(name);
        a.setCategory(category);
        a.setBreed(breed);
        a.setPrice(price);
        a.setLocation(location);
        return a;
    }
}