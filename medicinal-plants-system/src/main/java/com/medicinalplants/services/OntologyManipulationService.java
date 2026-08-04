package com.medicinalplants.services;

import com.medicinalplants.dto.PlantAddRequestDTO;
import com.medicinalplants.ontology.OntologyProvider;
import org.apache.jena.rdf.model.*;
import org.apache.jena.shared.Lock;
import org.apache.jena.vocabulary.RDF;
import org.apache.jena.vocabulary.RDFS;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class OntologyManipulationService {

    private static final String NAMESPACE =
            "http://www.semanticweb.org/user/ontologies/2026/3/medicinal_plants/";
    private static final String OWL_NS = "http://www.w3.org/2002/07/owl#";

    private final OntologyProvider ontologyProvider;
    private final SparqlQueryHelper sparqlQueryHelper;

    public OntologyManipulationService(OntologyProvider ontologyProvider,
                                       SparqlQueryHelper sparqlQueryHelper) {
        this.ontologyProvider = ontologyProvider;
        this.sparqlQueryHelper = sparqlQueryHelper;
    }

    public String addPlant(PlantAddRequestDTO request) {
        if (request == null || request.getName() == null || request.getName().isBlank()) {
            return "ГРЕШКА: Липсва name.";
        }

        String name = request.getName().trim();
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

            String safeBase = sparqlQueryHelper.sanitizeLocalName(name.replace(" ", "_"));

            Resource newClass = model.createResource(NAMESPACE + safeBase + "Class");
            Resource plantNameClass = model.createResource(NAMESPACE + "PlantName");
            Resource owlClass = model.createResource(OWL_NS + "Class");
            model.add(newClass, RDF.type, owlClass);
            model.add(newClass, RDFS.subClassOf, plantNameClass);
            model.add(newClass, RDFS.label, model.createLiteral(name, "bg"));

            Resource individual = model.createResource(NAMESPACE + safeBase);
            Resource namedIndividual = model.createResource(OWL_NS + "NamedIndividual");
            model.add(individual, RDF.type, namedIndividual);
            model.add(individual, RDF.type, newClass);
            model.add(individual, hasName, model.createLiteral(name));

            addLiteralIfPresent(model, individual, "hasLatinName", request.getLatinName());
            addLiteralIfPresent(model, individual, "hasFamilyName", request.getFamilyName());
            addLiteralIfPresent(model, individual, "hasBloomingPeriod", request.getBloomingPeriod());
            addLiteralIfPresent(model, individual, "recommendedDosage", request.getDosage());
            addLiteralIfPresent(model, individual, "imageURL", request.getImageUrl());

            if (request.getDescription() != null && !request.getDescription().isBlank()) {
                model.add(individual, RDFS.comment,
                        model.createLiteral(request.getDescription(), "bg"));
            }

            addSomeValuesFromRestrictions(model, newClass, "hasProperty", request.getProperties());
            addSomeValuesFromRestrictions(model, newClass, "treatsDisease", request.getDiseases());
            addSomeValuesFromRestrictions(model, newClass, "relievesSymptom", request.getSymptoms());
            addSomeValuesFromRestrictions(model, newClass, "preparedAs", request.getPreparations());
            addSomeValuesFromRestrictions(model, newClass, "contains", request.getCompounds());
            addSomeValuesFromRestrictions(model, newClass, "hasPlantPart", request.getPlantParts());

            if (request.getConservationStatus() != null && !request.getConservationStatus().isBlank()) {
                addSomeValuesFromRestriction(model, newClass, "hasConservationStatus",
                        request.getConservationStatus());
            }

            addHasValueRestrictions(model, newClass, "foundInRegion", request.getRegions());
            addHasValueRestrictions(model, newClass, "growsIn", request.getHabitats());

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
            Property hasName = model.createProperty(NAMESPACE + "hasName");
            ResIterator it = model.listSubjectsWithProperty(hasName, name);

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
                removeAttachedRestrictions(model, dynamicClass);
                model.removeAll(dynamicClass, null, null);
                model.removeAll(null, null, dynamicClass);
            }

            saveOntology(model);
            return "УСПЕХ: Изтрито растение '" + name + "' от онтологията.";

        } finally {
            model.getLock().leaveCriticalSection();
        }
    }

    private void addLiteralIfPresent(Model model, Resource individual,
                                     String propertyLocalName, String value) {
        if (value != null && !value.isBlank()) {
            model.add(individual, model.createProperty(NAMESPACE + propertyLocalName),
                    model.createLiteral(value));
        }
    }

    private void addSomeValuesFromRestrictions(Model model, Resource targetClass,
                                               String propertyLocalName, List<String> fillers) {
        if (fillers == null) return;
        for (String filler : fillers) {
            addSomeValuesFromRestriction(model, targetClass, propertyLocalName, filler);
        }
    }

    private void addSomeValuesFromRestriction(Model model, Resource targetClass,
                                              String propertyLocalName, String fillerLocalName) {
        String safeFillerName = sanitize(fillerLocalName);
        if (safeFillerName == null) return;

        Property onProperty = model.createProperty(NAMESPACE + propertyLocalName);
        Resource filler = model.createResource(NAMESPACE + safeFillerName);
        Resource restrictionType = model.createResource(OWL_NS + "Restriction");

        Resource restrictionNode = model.createResource();
        model.add(restrictionNode, RDF.type, restrictionType);
        model.add(restrictionNode, model.createProperty(OWL_NS, "onProperty"), onProperty);
        model.add(restrictionNode, model.createProperty(OWL_NS, "someValuesFrom"), filler);
        model.add(targetClass, RDFS.subClassOf, restrictionNode);
    }

    private void addHasValueRestrictions(Model model, Resource targetClass,
                                         String propertyLocalName, List<String> fillers) {
        if (fillers == null) return;
        for (String filler : fillers) {
            addHasValueRestriction(model, targetClass, propertyLocalName, filler);
        }
    }

    private void addHasValueRestriction(Model model, Resource targetClass,
                                        String propertyLocalName, String fillerLocalName) {
        String safeFillerName = sanitize(fillerLocalName);
        if (safeFillerName == null) return;

        Property onProperty = model.createProperty(NAMESPACE + propertyLocalName);
        Resource filler = model.createResource(NAMESPACE + safeFillerName);
        Resource restrictionType = model.createResource(OWL_NS + "Restriction");

        Resource restrictionNode = model.createResource();
        model.add(restrictionNode, RDF.type, restrictionType);
        model.add(restrictionNode, model.createProperty(OWL_NS, "onProperty"), onProperty);
        model.add(restrictionNode, model.createProperty(OWL_NS, "hasValue"), filler);
        model.add(targetClass, RDFS.subClassOf, restrictionNode);
    }

    private String sanitize(String localName) {
        if (localName == null || localName.isBlank()) return null;
        String safe = sparqlQueryHelper.sanitizeLocalName(localName);
        return safe.isEmpty() ? null : safe;
    }

    private void removeAttachedRestrictions(Model model, Resource cls) {
        List<RDFNode> blankNodes = new ArrayList<>();
        StmtIterator it = model.listStatements(cls, RDFS.subClassOf, (RDFNode) null);
        try {
            while (it.hasNext()) {
                RDFNode obj = it.next().getObject();
                if (obj.isAnon()) {
                    blankNodes.add(obj);
                }
            }
        } finally {
            it.close();
        }
        for (RDFNode bnode : blankNodes) {
            model.removeAll(bnode.asResource(), null, null);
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