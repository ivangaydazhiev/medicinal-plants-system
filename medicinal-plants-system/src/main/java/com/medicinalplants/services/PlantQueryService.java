package com.medicinalplants.services;

import com.medicinalplants.dto.PlantDTO;
import com.medicinalplants.dto.PlantSummaryDTO;
import com.medicinalplants.mappers.PlantMapper;
import com.medicinalplants.ontology.OntologyProvider;
import org.apache.jena.query.QuerySolution;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PlantQueryService {

    private final OntologyProvider ontologyProvider;
    private final SparqlQueryHelper queryHelper;
    private final PlantMapper plantMapper;

    public PlantQueryService(OntologyProvider ontologyProvider,
                             SparqlQueryHelper queryHelper,
                             PlantMapper plantMapper) {
        this.ontologyProvider = ontologyProvider;
        this.queryHelper = queryHelper;
        this.plantMapper = plantMapper;
    }

    public List<PlantSummaryDTO> getAllPlantsSummary() {
        String queryString = SparqlQueryHelper.PREFIX +
                "SELECT DISTINCT ?plantClass ?name ?latinName " +
                "?familyName ?image " +
                "WHERE { " +
                "  ?individual rdf:type owl:NamedIndividual . " +
                "  ?individual rdf:type ?plantClass . " +
                "  ?individual mp:hasName ?name . " +
                "  ?plantClass rdfs:subClassOf mp:PlantName . " +
                "  OPTIONAL { ?individual mp:hasLatinName ?latinName . } " +
                "  OPTIONAL { ?individual mp:hasFamilyName ?familyName . } " +
                "  OPTIONAL { ?individual mp:imageURL ?image . } " +
                "} ORDER BY ?name";

        List<PlantSummaryDTO> plants = new ArrayList<>();
        for (QuerySolution sol : queryHelper.executeSelectQuery(
                queryString, ontologyProvider.getModel())) {
            String className = sol.getResource("plantClass").getLocalName();
            plants.add(plantMapper.toSummary(sol, className));
        }
        return plants;
    }

    public PlantDTO getPlantByName(String name) {
        String queryString = SparqlQueryHelper.PREFIX +
                "SELECT DISTINCT ?plantClass ?latinName " +
                "?familyName ?dosage ?bloomingPeriod ?image " +
                "WHERE { " +
                "  ?individual rdf:type owl:NamedIndividual . " +
                "  ?individual rdf:type ?plantClass . " +
                "  ?individual mp:hasName ?nameVal . " +
                "  FILTER(STR(?nameVal) = \"" + queryHelper.escapeForSparqlString(name) + "\") " +
                "  ?plantClass rdfs:subClassOf mp:PlantName . " +
                "  OPTIONAL { ?individual mp:hasLatinName ?latinName . } " +
                "  OPTIONAL { ?individual mp:hasFamilyName ?familyName . } " +
                "  OPTIONAL { ?individual mp:recommendedDosage ?dosage . } " +
                "  OPTIONAL { ?individual mp:hasBloomingPeriod ?bloomingPeriod . } " +
                "  OPTIONAL { ?individual mp:imageURL ?image . } " +
                "} LIMIT 1";

        return queryHelper
                .executeSelectQuery(queryString, ontologyProvider.getModel())
                .stream()
                .findFirst()
                .map(sol -> plantMapper.toDetails(
                        sol,
                        sol.getResource("plantClass").getLocalName(),
                        name))
                .orElse(null);
    }
}