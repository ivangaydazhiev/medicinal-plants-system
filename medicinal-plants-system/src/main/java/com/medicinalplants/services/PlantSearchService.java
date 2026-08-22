package com.medicinalplants.services;

import com.medicinalplants.dto.PlantSearchResultDTO;
import com.medicinalplants.mappers.PlantMapper;
import com.medicinalplants.ontology.OntologyProvider;
import org.apache.jena.query.QuerySolution;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class PlantSearchService {

    private final OntologyProvider ontologyProvider;
    private final PlantMetadataService metadataService;
    private final SparqlQueryHelper sparqlQueryHelper;
    private final PlantMapper plantMapper;

    public PlantSearchService(OntologyProvider ontologyProvider,
                              PlantMetadataService metadataService,
                              SparqlQueryHelper sparqlQueryHelper,
                              PlantMapper plantMapper) {
        this.ontologyProvider = ontologyProvider;
        this.metadataService = metadataService;
        this.sparqlQueryHelper = sparqlQueryHelper;
        this.plantMapper = plantMapper;
    }

    public List<PlantSearchResultDTO> findByDisease(String disease) {
        return searchBySomeValuesFromLabel("treatsDisease", disease);
    }

    public List<PlantSearchResultDTO> findBySymptom(String symptom) {
        return searchBySomeValuesFromLabel("relievesSymptom", symptom);
    }

    public List<PlantSearchResultDTO> findByRegion(String region) {
        return searchByHasValueLocalName("foundInRegion", region);
    }

    public List<PlantSearchResultDTO> findByProperty(String property) {
        return searchBySomeValuesFromLabel("hasProperty", property);
    }

    public List<String> getAllDiseases() {
        return metadataService.getUsedSubclassLabels("Disease", "treatsDisease");
    }

    public List<String> getAllSymptoms() {
        return metadataService.getUsedSubclassLabels("Symptom", "relievesSymptom");
    }

    public List<String> getAllProperties() {
        return metadataService.getUsedSubclassLabels("MedicinalProperty", "hasProperty");
    }

    public List<PlantSearchResultDTO> findBySymptomAndDisease(String symptomLabel, String diseaseLabel) {
        boolean hasSymptom = symptomLabel != null && !symptomLabel.isBlank();
        boolean hasDisease = diseaseLabel != null && !diseaseLabel.isBlank();

        if (!hasSymptom && !hasDisease) return List.of();
        if (hasSymptom && !hasDisease) return searchBySomeValuesFromLabel("relievesSymptom", symptomLabel);
        if (!hasSymptom && hasDisease) return searchBySomeValuesFromLabel("treatsDisease", diseaseLabel);

        String queryString = SparqlQueryHelper.PREFIX +
                "SELECT DISTINCT ?individual ?plantClass ?name ?latinName ?dosage ?image " +
                "WHERE { " +
                "  ?individual rdf:type owl:NamedIndividual . " +
                "  ?individual rdf:type ?plantClass . " +
                "  ?individual mp:hasName ?name . " +
                "  ?plantClass rdfs:subClassOf mp:PlantName . " +
                "  ?plantClass rdfs:subClassOf ?symptomRestriction . " +
                "  ?symptomRestriction rdf:type owl:Restriction . " +
                "  ?symptomRestriction owl:onProperty mp:relievesSymptom . " +
                "  ?symptomRestriction owl:someValuesFrom ?symptomClass . " +
                "  ?symptomClass rdfs:label ?symptomLabel . " +
                "  FILTER(lang(?symptomLabel) = 'bg' && STR(?symptomLabel) = \""
                + sparqlQueryHelper.escapeForSparqlString(symptomLabel) + "\") " +
                "  ?plantClass rdfs:subClassOf ?diseaseRestriction . " +
                "  ?diseaseRestriction rdf:type owl:Restriction . " +
                "  ?diseaseRestriction owl:onProperty mp:treatsDisease . " +
                "  ?diseaseRestriction owl:someValuesFrom ?diseaseClass . " +
                "  ?diseaseClass rdfs:label ?diseaseLabel . " +
                "  FILTER(lang(?diseaseLabel) = 'bg' && STR(?diseaseLabel) = \""
                + sparqlQueryHelper.escapeForSparqlString(diseaseLabel) + "\") " +
                "  OPTIONAL { ?individual mp:hasLatinName ?latinName . } " +
                "  OPTIONAL { ?individual mp:recommendedDosage ?dosage . } " +
                "  OPTIONAL { ?individual mp:imageURL ?image . } " +
                "} ORDER BY ?name";

        return executeAndMap(queryString);
    }

    public List<PlantSearchResultDTO> findByConservationStatus(String statusLocalName) {
        String queryString = SparqlQueryHelper.PREFIX +
                "SELECT DISTINCT ?individual ?plantClass ?name ?latinName ?dosage ?image " +
                "WHERE { " +
                "  ?individual rdf:type owl:NamedIndividual . " +
                "  ?individual rdf:type ?plantClass . " +
                "  ?individual mp:hasName ?name . " +
                "  ?plantClass rdfs:subClassOf mp:PlantName . " +
                "  ?plantClass rdfs:subClassOf ?restriction . " +
                "  ?restriction rdf:type owl:Restriction . " +
                "  ?restriction owl:onProperty mp:hasConservationStatus . " +
                "  ?restriction owl:someValuesFrom mp:" + sparqlQueryHelper.sanitizeLocalName(statusLocalName) + " . " +
                "  OPTIONAL { ?individual mp:hasLatinName ?latinName . } " +
                "  OPTIONAL { ?individual mp:recommendedDosage ?dosage . } " +
                "  OPTIONAL { ?individual mp:imageURL ?image . } " +
                "} ORDER BY ?name";

        return executeAndMap(queryString);
    }

    public List<PlantSearchResultDTO> findToxicPlants() {
        String queryString = SparqlQueryHelper.PREFIX +
                "SELECT DISTINCT ?individual ?plantClass ?name ?latinName ?dosage ?image " +
                "WHERE { " +
                "  ?individual rdf:type owl:NamedIndividual . " +
                "  ?individual rdf:type ?plantClass . " +
                "  ?individual mp:hasName ?name . " +
                "  ?plantClass rdfs:subClassOf mp:PlantName . " +
                "  ?plantClass rdfs:subClassOf ?restriction . " +
                "  ?restriction rdf:type owl:Restriction . " +
                "  ?restriction owl:onProperty mp:contains . " +
                "  ?restriction owl:someValuesFrom ?compound . " +
                "  ?compound rdfs:subClassOf mp:ToxicCompound . " +
                "  OPTIONAL { ?individual mp:hasLatinName ?latinName . } " +
                "  OPTIONAL { ?individual mp:recommendedDosage ?dosage . } " +
                "  OPTIONAL { ?individual mp:imageURL ?image . } " +
                "} ORDER BY ?name";

        return executeAndMap(queryString);
    }

    private List<PlantSearchResultDTO> searchBySomeValuesFromLabel(String property, String value) {
        String queryString = SparqlQueryHelper.PREFIX +
                "SELECT DISTINCT ?individual ?plantClass ?name " +
                "?latinName ?dosage ?image " +
                "WHERE { " +
                "  ?individual rdf:type owl:NamedIndividual . " +
                "  ?individual rdf:type ?plantClass . " +
                "  ?individual mp:hasName ?name . " +
                "  ?plantClass rdfs:subClassOf mp:PlantName . " +
                "  ?plantClass rdfs:subClassOf ?restriction . " +
                "  ?restriction rdf:type owl:Restriction . " +
                "  ?restriction owl:onProperty mp:" + property + " . " +
                "  ?restriction owl:someValuesFrom ?targetClass . " +
                "  ?targetClass rdfs:label ?label . " +
                "  FILTER(lang(?label) = 'bg' && STR(?label) = \"" + sparqlQueryHelper.escapeForSparqlString(value) + "\") " +
                "  OPTIONAL { ?individual mp:hasLatinName ?latinName . } " +
                "  OPTIONAL { ?individual mp:recommendedDosage ?dosage . } " +
                "  OPTIONAL { ?individual mp:imageURL ?image . } " +
                "} ORDER BY ?name";

        return executeAndMap(queryString);
    }

    private List<PlantSearchResultDTO> searchByHasValueLocalName(String property, String localName) {
        String queryString = SparqlQueryHelper.PREFIX +
                "SELECT DISTINCT ?individual ?plantClass ?name " +
                "?latinName ?dosage ?image " +
                "WHERE { " +
                "  ?individual rdf:type owl:NamedIndividual . " +
                "  ?individual rdf:type ?plantClass . " +
                "  ?individual mp:hasName ?name . " +
                "  ?plantClass rdfs:subClassOf mp:PlantName . " +
                "  ?plantClass rdfs:subClassOf ?restriction . " +
                "  ?restriction rdf:type owl:Restriction . " +
                "  ?restriction owl:onProperty mp:" + property + " . " +
                "  ?restriction owl:hasValue mp:" + sparqlQueryHelper.sanitizeLocalName(localName) + " . " +
                "  OPTIONAL { ?individual mp:hasLatinName ?latinName . } " +
                "  OPTIONAL { ?individual mp:recommendedDosage ?dosage . } " +
                "  OPTIONAL { ?individual mp:imageURL ?image . } " +
                "} ORDER BY ?name";

        return executeAndMap(queryString);
    }

    private List<PlantSearchResultDTO> executeAndMap(String queryString) {
        List<PlantSearchResultDTO> results = new ArrayList<>();
        for (QuerySolution sol : sparqlQueryHelper.executeSelectQuery(
                queryString, ontologyProvider.getModel())) {
            String className = sol.getResource("plantClass").getLocalName();
            results.add(plantMapper.toSearchResult(sol, className));
        }
        return results;
    }

    public List<String> extractRecognizedSymptoms(String freeText) {
        return extractMatches(freeText, getAllSymptoms());
    }

    public List<String> extractRecognizedDiseases(String freeText) {
        return extractMatches(freeText, getAllDiseases());
    }

    private List<String> extractMatches(String freeText, List<String> knownTerms) {
        if (freeText == null || freeText.isBlank()) return List.of();

        String normalizedText = freeText.toLowerCase(new Locale("bg"));
        List<String> matches = new ArrayList<>();

        for (String term : knownTerms) {
            String normalizedTerm = term.toLowerCase(new Locale("bg"));
            if (normalizedText.contains(normalizedTerm)) {
                matches.add(term);
            }
        }
        return matches;
    }
}