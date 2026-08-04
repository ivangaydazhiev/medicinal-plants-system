package com.medicinalplants.services;

import com.medicinalplants.dto.OntologyOptionDTO;
import com.medicinalplants.ontology.OntologyProvider;
import org.apache.jena.query.QuerySolution;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PlantMetadataService {

    private final OntologyProvider ontologyProvider;
    private final SparqlQueryHelper queryHelper;

    public PlantMetadataService(OntologyProvider ontologyProvider,
                                SparqlQueryHelper queryHelper) {
        this.ontologyProvider = ontologyProvider;
        this.queryHelper = queryHelper;
    }

    public List<String> getPlantProperties(
            String plantClassName, String property) {
        return getLabelsBySomeValuesFrom(plantClassName, property);
    }

    public List<String> getPlantRegions(String plantClassName) {
        return getLabelsByHasValue(plantClassName, "foundInRegion");
    }

    public List<String> getPlantHabitats(String plantClassName) {
        return getLabelsByHasValue(plantClassName, "growsIn");
    }

    public String getConservationStatus(String plantClassName) {
        List<String> statuses = getLabelsBySomeValuesFrom(
                plantClassName, "hasConservationStatus");
        return statuses.isEmpty() ? "" : statuses.get(0);
    }

    public String getClassComment(String plantClassName) {
        String queryString = SparqlQueryHelper.PREFIX +
                "SELECT ?comment " +
                "WHERE { " +
                "  { mp:" + plantClassName + " rdfs:comment ?comment . } " +
                "  UNION " +
                "  { ?individual rdf:type mp:" + plantClassName + " . " +
                "    ?individual rdfs:comment ?comment . } " +
                "  FILTER(langMatches(lang(?comment), 'bg')) " +
                "} LIMIT 1";

        return queryHelper
                .executeSelectQuery(queryString,
                        ontologyProvider.getModel())
                .stream()
                .filter(sol -> sol.contains("comment"))
                .map(sol -> queryHelper.cleanValue(
                        sol.get("comment").toString()))
                .findFirst()
                .orElse("");
    }

    public List<String> getUsedSubclassLabels(String parentClass, String owlProperty) {
        String queryString = SparqlQueryHelper.PREFIX +
                "SELECT DISTINCT ?label " +
                "WHERE { " +
                "  ?cls rdfs:subClassOf+ mp:" + parentClass + " . " +
                "  ?cls rdfs:label ?label . " +
                "  FILTER(langMatches(lang(?label), 'bg')) " +
                "  FILTER(?cls != mp:" + parentClass + ") " +
                "  ?plantClass rdfs:subClassOf mp:PlantName . " +
                "  ?plantClass rdfs:subClassOf ?restriction . " +
                "  ?restriction rdf:type owl:Restriction . " +
                "  ?restriction owl:onProperty mp:" + owlProperty + " . " +
                "  ?restriction owl:someValuesFrom ?cls . " +
                "} ORDER BY ?label";

        List<String> result = new ArrayList<>();
        for (QuerySolution sol : queryHelper.executeSelectQuery(
                queryString, ontologyProvider.getModel())) {
            result.add(queryHelper.cleanValue(sol.get("label").toString()));
        }
        return result;
    }


    public List<OntologyOptionDTO> getClassOptions(String parentClass) {
        String queryString = SparqlQueryHelper.PREFIX +
                "SELECT DISTINCT ?cls ?label " +
                "WHERE { " +
                "  ?cls rdfs:subClassOf+ mp:" + parentClass + " . " +
                "  ?cls rdfs:label ?label . " +
                "  FILTER(langMatches(lang(?label), 'bg')) " +
                "  FILTER(?cls != mp:" + parentClass + ") " +
                "} ORDER BY ?label";

        List<OntologyOptionDTO> result = new ArrayList<>();
        for (QuerySolution sol : queryHelper.executeSelectQuery(
                queryString, ontologyProvider.getModel())) {
            String localName = sol.getResource("cls").getLocalName();
            String label = queryHelper.cleanValue(sol.get("label").toString());
            result.add(new OntologyOptionDTO(localName, label));
        }
        return result;
    }


    public List<OntologyOptionDTO> getIndividualOptions(String parentClass) {
        String queryString = SparqlQueryHelper.PREFIX +
                "SELECT DISTINCT ?ind ?label " +
                "WHERE { " +
                "  ?ind rdf:type mp:" + parentClass + " . " +
                "  ?ind rdfs:label ?label . " +
                "  FILTER(langMatches(lang(?label), 'bg')) " +
                "} ORDER BY ?label";

        List<OntologyOptionDTO> result = new ArrayList<>();
        for (QuerySolution sol : queryHelper.executeSelectQuery(
                queryString, ontologyProvider.getModel())) {
            String localName = sol.getResource("ind").getLocalName();
            String label = queryHelper.cleanValue(sol.get("label").toString());
            result.add(new OntologyOptionDTO(localName, label));
        }
        return result;
    }

    private List<String> getLabelsBySomeValuesFrom(
            String plantClassName, String property) {
        String queryString = SparqlQueryHelper.PREFIX +
                "SELECT DISTINCT ?label " +
                "WHERE { " +
                "  mp:" + plantClassName +
                "    rdfs:subClassOf ?restriction . " +
                "  ?restriction rdf:type owl:Restriction . " +
                "  ?restriction owl:onProperty mp:" + property + " . " +
                "  ?restriction owl:someValuesFrom ?value . " +
                "  OPTIONAL { ?value rdfs:label ?label . " +
                "    FILTER(langMatches(lang(?label), 'bg')) } " +
                "} ";

        return extractLabels(queryString);
    }

    private List<String> getLabelsByHasValue(
            String plantClassName, String property) {
        String queryString = SparqlQueryHelper.PREFIX +
                "SELECT DISTINCT ?label " +
                "WHERE { " +
                "  mp:" + plantClassName +
                "    rdfs:subClassOf ?restriction . " +
                "  ?restriction rdf:type owl:Restriction . " +
                "  ?restriction owl:onProperty mp:" + property + " . " +
                "  ?restriction owl:hasValue ?value . " +
                "  OPTIONAL { ?value rdfs:label ?label . " +
                "    FILTER(langMatches(lang(?label), 'bg')) } " +
                "} ";

        return extractLabels(queryString);
    }

    private List<String> extractLabels(String queryString) {
        List<String> result = new ArrayList<>();
        for (QuerySolution sol : queryHelper.executeSelectQuery(
                queryString, ontologyProvider.getModel())) {
            if (sol.contains("label")) {
                String val = queryHelper.cleanValue(
                        sol.get("label").toString());
                if (!val.isEmpty()) result.add(val);
            }
        }
        return result;
    }
}