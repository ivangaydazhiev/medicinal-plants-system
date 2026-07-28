package com.medicinalplants.mappers;

import com.medicinalplants.dto.PlantDTO;
import com.medicinalplants.dto.PlantSearchResultDTO;
import com.medicinalplants.dto.PlantSummaryDTO;
import com.medicinalplants.services.PlantMetadataService;
import com.medicinalplants.services.SparqlQueryHelper;
import org.apache.jena.query.QuerySolution;
import org.springframework.stereotype.Component;

@Component
public class PlantMapper {

    private final SparqlQueryHelper sparqlService;
    private final PlantMetadataService metadataService;

    public PlantMapper(SparqlQueryHelper sparqlService,
                       PlantMetadataService metadataService) {
        this.sparqlService = sparqlService;
        this.metadataService = metadataService;
    }

    public PlantSummaryDTO toSummary(QuerySolution sol, String className) {
        PlantSummaryDTO plant = new PlantSummaryDTO();
        plant.setName(sparqlService.getValue(sol, "name"));
        plant.setLatinName(sparqlService.getValue(sol, "latinName"));
        plant.setFamilyName(sparqlService.getValue(sol, "familyName"));
        plant.setImageUrl(sparqlService.getValue(sol, "image"));
        plant.setConservationStatus(
                metadataService.getConservationStatus(className));
        return plant;
    }

    public PlantDTO toDetails(QuerySolution sol, String className,
                              String name) {
        PlantDTO plant = new PlantDTO();
        plant.setName(name);
        plant.setLatinName(sparqlService.getValue(sol, "latinName"));
        plant.setFamilyName(sparqlService.getValue(sol, "familyName"));
        plant.setDosage(sparqlService.getValue(sol, "dosage"));
        plant.setBloomingPeriod(sparqlService.getValue(sol, "bloomingPeriod"));
        plant.setImageUrl(sparqlService.getValue(sol, "image"));
        plant.setDescription(metadataService.getClassComment(className));
        plant.setProperties(
                metadataService.getPlantProperties(className, "hasProperty"));
        plant.setDiseases(
                metadataService.getPlantProperties(className, "treatsDisease"));
        plant.setSymptoms(
                metadataService.getPlantProperties(className, "relievesSymptom"));
        plant.setPreparations(
                metadataService.getPlantProperties(className, "preparedAs"));
        plant.setCompounds(
                metadataService.getPlantProperties(className, "contains"));
        plant.setRegions(metadataService.getPlantRegions(className));
        plant.setConservationStatus(
                metadataService.getConservationStatus(className));
        plant.setHabitats(metadataService.getPlantHabitats(className));
        return plant;
    }

    public PlantSearchResultDTO toSearchResult(QuerySolution sol,
                                               String className) {
        PlantSearchResultDTO result = new PlantSearchResultDTO();
        result.setName(sparqlService.getValue(sol, "name"));
        result.setLatinName(sparqlService.getValue(sol, "latinName"));
        result.setImageUrl(sparqlService.getValue(sol, "image"));
        result.setDosage(sparqlService.getValue(sol, "dosage"));
        result.setProperties(
                metadataService.getPlantProperties(className, "hasProperty"));
        result.setDiseases(
                metadataService.getPlantProperties(className, "treatsDisease"));
        result.setSymptoms(
                metadataService.getPlantProperties(className, "relievesSymptom"));
        result.setPreparations(
                metadataService.getPlantProperties(className, "preparedAs"));
        return result;
    }
}