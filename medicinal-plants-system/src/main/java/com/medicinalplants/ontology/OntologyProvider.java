package com.medicinalplants.ontology;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
public class OntologyProvider {

    private final Model model;

    public OntologyProvider() {
        this.model = loadOntology();
    }

    private Model loadOntology() {
        String path = "files/medicinal_plants.ttl";

        try {
            ClassPathResource resource = new ClassPathResource(path);

            if (!resource.exists()) {
                System.err.println(
                        "Грешка: Файлът на онтологията не е намерен: "
                                + path);
                throw new RuntimeException(
                        "Онтологията не може да се зареди — "
                                + "файлът не съществува: " + path);
            }

            InputStream inputStream = resource.getInputStream();
            Model loaded = ModelFactory.createDefaultModel();
            loaded.read(inputStream, null, "TURTLE");

            if (loaded.isEmpty()) {
                System.err.println(
                        "Грешка: Онтологията е празна!");
                throw new RuntimeException(
                        "Онтологията е заредена но е празна!");
            }

            System.out.println(
                    "Онтологията е заредена успешно!");
            System.out.println(
                    "Брой triple-та: " + loaded.size());

            return loaded;

        } catch (RuntimeException e) {
            throw e;
        } catch (IOException e) {
            System.err.println(
                    "Грешка при зареждане на онтологията: "
                            + e.getMessage());
            throw new RuntimeException(
                    "Неочаквана грешка при зареждане: "
                            + e.getMessage(), e);
        }
    }

    public Model getModel() {
        return model;
    }
}