import axios from 'axios';

const API = axios.create({
    baseURL: 'http://localhost:8080/api',
});


export const getAllPlants = () => API.get('/plants');
export const getPlantByName = (name) => API.get(`/plants/${name}`);


export const getPlantsByDisease = (disease) =>
    API.get(`/plants/by-disease/${disease}`)
export const getPlantsBySymptom = (symptom) =>
    API.get(`/plants/by-symptom/${symptom}`)
export const getPlantsByRegion = (region) =>
    API.get(`/plants/by-region/${region}`)
export const getPlantsByProperty = (property) =>
    API.get(`/plants/by-property/${property}`)


export const getAllDiseases = () => API.get('/plants/diseases')
export const getAllSymptoms = () => API.get('/plants/symptoms')
export const getAllProperties = () => API.get('/plants/properties')



export const getReviews = (plantName) =>
    API.get(`/reviews/${plantName}`);
export const addReview = (plantName, authorName, comment, rating) =>
    API.post(`/reviews/${encodeURIComponent(plantName)}`, null, {
        params: { authorName, comment, rating }
    });


export const agentSearch = (type, value) =>
    API.get(`/agents/search?type=${type}&value=${value}`);
export const agentRecommend = (symptom) =>
    API.get(`/agents/recommend?symptom=${symptom}`);

export const addPlant = (payload) =>
    API.post('/agents/ontology/add', payload);

export const deletePlant = (plantName) =>
    API.delete(`/agents/ontology/delete/${encodeURIComponent(plantName)}`);

export const getPropertyOptions = () => API.get('/ontology/options/properties');
export const getDiseaseOptions = () => API.get('/ontology/options/diseases');
export const getSymptomOptions = () => API.get('/ontology/options/symptoms');
export const getPreparationOptions = () => API.get('/ontology/options/preparations');
export const getCompoundOptions = () => API.get('/ontology/options/compounds');
export const getPlantPartOptions = () => API.get('/ontology/options/plant-parts');
export const getConservationStatusOptions = () => API.get('/ontology/options/conservation-statuses');
export const getRegionOptions = () => API.get('/ontology/options/regions');
export const getHabitatOptions = () => API.get('/ontology/options/habitats');