
# Medicinal Plants Recommendation System

A web-based system for discovering and recommending medicinal plants in Bulgaria. The application combines semantic search, an OWL/RDF ontology and a multi-agent architecture to provide plant information and personalized recommendations.

## Features

- Search medicinal plants by diseases, symptoms, properties and regions.
- Combine disease and symptom criteria to refine search results.
- Get personalized medicinal plant recommendations.
- View detailed information about plants, including their properties and usage.
- User registration, login and role-based access control.
- Personal search history, reviews and ratings.
- Admin functionality for adding and removing plants from the ontology.

## Tech Stack

- **Backend:** Java, Spring Boot, Spring Security, Apache Jena, JADE
- **Frontend:** React, Vite
- **Database:** PostgreSQL
- **Ontology:** OWL/RDF, SPARQL
- **Authentication:** JWT

## Agent Architecture

The system uses a multi-agent architecture implemented with JADE and FIPA ACL communication:

- `UserAgent` — coordinates communication between the REST layer and other agents.
- `SearchAgent` — handles searches by symptoms, diseases, regions and properties.
- `RecommendationAgent` — generates recommendations based on symptoms and diseases.
- `OntologyAgent` — manages ontology data, including adding and removing plants.

## Documentation

Full project documentation is available in `Documentation.pdf`.
