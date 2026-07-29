package com.medicinalplants.ontology;

import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

@Component
public class OntologyProvider {

    @Value("${ontology.file.path}")
    private String ontologyFilePath;

    private Model model;

    public Model getModel() {
        if (model == null) {
            model = loadOntology();
        }
        return model;
    }

    private Model loadOntology() {
        try {
            File externalFile = new File(ontologyFilePath);

            if (!externalFile.exists()) {
                System.out.println(
                        "[OntologyProvider] Външен файл не съществува, копирам начална версия от classpath: "
                                + externalFile.getAbsolutePath());
                copyFromClasspathSeed(externalFile);
            }

            Model loaded = ModelFactory.createDefaultModel();
            try (InputStream inputStream = new FileInputStream(externalFile)) {
                loaded.read(inputStream, null, "TURTLE");
            }

            if (loaded.isEmpty()) {
                throw new RuntimeException("Онтологията е заредена, но е празна: "
                        + externalFile.getAbsolutePath());
            }

            System.out.println("[OntologyProvider] Онтологията е заредена успешно от: "
                    + externalFile.getAbsolutePath());
            System.out.println("[OntologyProvider] Брой triple-та: " + loaded.size());

            return loaded;

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Грешка при зареждане на онтологията: " + e.getMessage(), e);
        }
    }

    private void copyFromClasspathSeed(File targetFile) throws IOException {
        ClassPathResource seedResource = new ClassPathResource("files/medicinal_plants.ttl");
        if (!seedResource.exists()) {
            throw new RuntimeException(
                    "Нито external файл, нито classpath seed файл са намерени за онтологията.");
        }

        File parentDir = targetFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            Files.createDirectories(parentDir.toPath());
        }

        try (InputStream in = seedResource.getInputStream();
             FileOutputStream out = new FileOutputStream(targetFile)) {
            in.transferTo(out);
        }
    }

    public String getOntologyFilePath() {
        return ontologyFilePath;
    }
}