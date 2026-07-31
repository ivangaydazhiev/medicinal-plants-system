package com.medicinalplants.services;

import com.medicinalplants.ontology.OntologyProvider;
import org.apache.jena.rdf.model.*;
import org.apache.jena.shared.Lock;
import org.apache.jena.vocabulary.RDF;
import org.apache.jena.vocabulary.RDFS;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;

@Service
public class OntologyManipulationService {

    private static final String NAMESPACE =
            "http://www.semanticweb.org/user/ontologies/2026/3/medicinal_plants/";

    private final OntologyProvider ontologyProvider;

    public OntologyManipulationService(OntologyProvider ontologyProvider) {
        this.ontologyProvider = ontologyProvider;
    }

    public String addPlant(String name, String latinName,
                           String familyName, String description,
                           String bloomingPeriod, String dosage,
                           String imageUrl) {
        if (name == null || name.isBlank()) {
            return "ГРЕШКА: Липсва name.";
        }

        Model model = ontologyProvider.getModel();

        model.getLock().enterCriticalSection(Lock.WRITE);
        try {
            Property hasName = model.createProperty(NAMESPACE + "hasName");
            ResIterator existingIt = model.listSubjectsWithProperty(hasName, name);
            if (existingIt.hasNext()) {
                existingIt.close();
                return "ГРЕШКА: Растението '" + name + "' вече съществува.";
            }
            existingIt.close();

            Resource newClass = model.createResource(
                    NAMESPACE + name.replace(" ", "_") + "Class");
            Resource plantNameClass = model.createResource(NAMESPACE + "PlantName");
            Resource owlClass = model.createResource(
                    "http://www.w3.org/2002/07/owl#Class");
            model.add(newClass, RDF.type, owlClass);
            model.add(newClass, RDFS.subClassOf, plantNameClass);
            model.add(newClass, RDFS.label, model.createLiteral(name, "bg"));

            Resource individual = model.createResource(
                    NAMESPACE + name.replace(" ", "_"));
            Resource namedIndividual = model.createResource(
                    "http://www.w3.org/2002/07/owl#NamedIndividual");
            model.add(individual, RDF.type, namedIndividual);
            model.add(individual, RDF.type, newClass);

            model.add(individual, hasName, model.createLiteral(name));

            if (latinName != null && !latinName.isBlank())
                model.add(individual,
                        model.createProperty(NAMESPACE + "hasLatinName"),
                        model.createLiteral(latinName));

            if (familyName != null && !familyName.isBlank())
                model.add(individual,
                        model.createProperty(NAMESPACE + "hasFamilyName"),
                        model.createLiteral(familyName));

            if (description != null && !description.isBlank())
                model.add(individual, RDFS.comment,
                        model.createLiteral(description, "bg"));

            if (bloomingPeriod != null && !bloomingPeriod.isBlank())
                model.add(individual,
                        model.createProperty(NAMESPACE + "hasBloomingPeriod"),
                        model.createLiteral(bloomingPeriod));

            if (dosage != null && !dosage.isBlank())
                model.add(individual,
                        model.createProperty(NAMESPACE + "recommendedDosage"),
                        model.createLiteral(dosage));

            if (imageUrl != null && !imageUrl.isBlank())
                model.add(individual,
                        model.createProperty(NAMESPACE + "imageURL"),
                        model.createLiteral(imageUrl));

            saveOntology(model);
            return "УСПЕХ: Добавено растение '" + name + "' в онтологията.";

        } finally {
            model.getLock().leaveCriticalSection();
        }
    }

    public String deletePlant(String name) {

        Model model = ontologyProvider.getModel();

        model.getLock().enterCriticalSection(Lock.WRITE);
        try {
            Property hasName = model.createProperty(
                    NAMESPACE + "hasName");

            ResIterator it = model.listSubjectsWithProperty(
                    hasName, name);

            if (!it.hasNext()) {
                it.close();
                return "ГРЕШКА: Не е намерено растение '" + name + "'.";
            }

            Resource individual = it.nextResource();
            it.close();

            Resource dynamicClass = findDynamicClassForIndividual(model, individual);

            model.removeAll(individual, null, null);
            model.removeAll(null, null, individual);

            if (dynamicClass != null && !hasOtherIndividuals(model, dynamicClass)) {
                model.removeAll(dynamicClass, null, null);
                model.removeAll(null, null, dynamicClass);
            }

            saveOntology(model);
            return "УСПЕХ: Изтрито растение '" + name + "' от онтологията.";

        } finally {
            model.getLock().leaveCriticalSection();
        }
    }

    private Resource findDynamicClassForIndividual(Model model, Resource individual) {
        Resource plantNameClass = model.createResource(NAMESPACE + "PlantName");

        StmtIterator types = model.listStatements(individual, RDF.type, (RDFNode) null);
        try {
            while (types.hasNext()) {
                Statement stmt = types.next();
                RDFNode typeNode = stmt.getObject();
                if (!typeNode.isResource()) continue;

                Resource typeRes = typeNode.asResource();
                String localName = typeRes.getLocalName();

                if (localName != null
                        && localName.endsWith("Class")
                        && model.contains(typeRes, RDFS.subClassOf, plantNameClass)) {
                    return typeRes;
                }
            }
        } finally {
            types.close();
        }
        return null;
    }


    private boolean hasOtherIndividuals(Model model, Resource dynamicClass) {
        StmtIterator it = model.listStatements(null, RDF.type, dynamicClass);
        try {
            return it.hasNext();
        } finally {
            it.close();
        }
    }

    private void saveOntology(Model model) {
        try {
            String path = ontologyProvider.getOntologyFilePath();
            File targetFile = new File(path);

            try (FileOutputStream out = new FileOutputStream(targetFile)) {
                model.write(out, "TURTLE");
                System.out.println(
                        "[OntologyManipulationService] Онтологията е записана: "
                                + targetFile.getAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println(
                    "[OntologyManipulationService] Грешка при запис: " + e.getMessage());
        }
    }
}