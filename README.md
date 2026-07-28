# Medicinal Plants Ontology System

A system for discovering medicinal plants in Bulgaria, built on an OWL ontology and a multi-agent architecture.

## Tech Stack
- **Backend:** Spring Boot, Apache Jena (SPARQL/OWL), JADE (FIPA ACL agents), PostgreSQL
- **Frontend:** React, Vite
- **Ontology:** OWL/RDF, 10 medicinal plants with diseases, symptoms, properties, and regions

## Agent Architecture
- `UserAgent` — coordinator, receives requests from the REST layer
- `SearchAgent` — search by symptom / disease / region / property
- `RecommendationAgent` — generates recommendations based on symptoms/diseases
- `OntologyAgent` — adds/deletes plants in the ontology at runtime

## Documentation
Full project documentation is available in `Documentation.pdf`.