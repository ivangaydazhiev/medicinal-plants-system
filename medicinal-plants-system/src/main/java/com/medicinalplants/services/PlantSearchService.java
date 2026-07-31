package com.medicinalplants.services;

import com.medicinalplants.dto.PlantSearchResultDTO;
import com.medicinalplants.mappers.PlantMapper;
import com.medicinalplants.ontology.OntologyProvider;
import org.apache.jena.query.QuerySolution;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PlantSearchService {

    private final OntologyProvider ontologyProvider;
    private final PlantMetadataService metadataService;
    private final SparqlQueryHelper sparqlQueryHelper;
    private final PlantMapper plantMapper;
    private final SearchHistoryService searchHistoryService;

    public PlantSearchService(OntologyProvider ontologyProvider,
                              PlantMetadataService metadataService,
                              SparqlQueryHelper sparqlQueryHelper,
                              PlantMapper plantMapper,
                              SearchHistoryService searchHistoryService) {
        this.ontologyProvider = ontologyProvider;
        this.metadataService = metadataService;
        this.sparqlQueryHelper = sparqlQueryHelper;
        this.plantMapper = plantMapper;
        this.searchHistoryService = searchHistoryService;
    }

  

    public List<PlantSearchResultDTO> getPlantsByDisease(String disease) {
        List<PlantSearchResultDTO> results = findByDisease(disease);
        searchHistoryService.save("DISEASE", disease, results.size());
        return results;
    }

    public List<PlantSearchResultDTO> getPlantsBySymptom(String symptom) {
        List<PlantSearchResultDTO> results = findBySymptom(symptom);
        searchHistoryService.save("SYMPTOM", symptom, results.size());
        return results;
    }

    public List<PlantSearchResultDTO> getPlantsByRegion(String region) {
        List<PlantSearchResultDTO> results = findByRegion(region);
        searchHistoryService.save("REGION", region, results.size());
        return results;
    }

    public List<PlantSearchResultDTO> getPlantsByProperty(String property) {
        List<PlantSearchResultDTO> results = findByProperty(property);
        searchHistoryService.save("PROPERTY", property, results.size());
        return results;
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
}