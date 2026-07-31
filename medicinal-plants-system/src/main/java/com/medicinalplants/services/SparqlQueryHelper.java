package com.medicinalplants.services;

import org.apache.jena.query.*;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.shared.Lock;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class SparqlQueryHelper {

    public static final String PREFIX =
            "PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#> " +
                    "PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#> " +
                    "PREFIX owl: <http://www.w3.org/2002/07/owl#> " +
                    "PREFIX mp: <http://www.semanticweb.org/user/ontologies/2026/3/medicinal_plants/> ";

    public List<QuerySolution> executeSelectQuery(String queryString,
                                                  Model model) {
        List<QuerySolution> solutions = new ArrayList<>();
        Query query = QueryFactory.create(queryString);

        model.getLock().enterCriticalSection(Lock.READ);
        try {
            try (QueryExecution qexec = QueryExecutionFactory.create(
                    query, model)) {
                ResultSet rs = qexec.execSelect();
                while (rs.hasNext()) {
                    solutions.add(rs.nextSolution());
                }
            }
        } finally {
            model.getLock().leaveCriticalSection();
        }

        return solutions;
    }

    public String getValue(QuerySolution sol, String var) {
        if (sol.contains(var)) {
            return cleanValue(sol.get(var).toString());
        }
        return "";
    }

    public String cleanValue(String value) {
        if (value == null) return "";
        if (value.contains("@")) {
            value = value.substring(0, value.lastIndexOf("@"));
        }
        value = value.replace("\"", "");
        return value.trim();
    }

    public String escapeForSparqlString(String input) {
        if (input == null) return "";
        return input
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    public String sanitizeLocalName(String input) {
        if (input == null) return "";
        return input.replaceAll("[^a-zA-Z0-9_]", "");
    }
}