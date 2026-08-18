import axios from 'axios';
import { isTokenExpired } from '../utils/jwt';

const API = axios.create({
    baseURL: 'http://localhost:8080/api',
});

const AUTH_STORAGE_KEY = 'medicinal_plants_auth';

API.interceptors.request.use((config) => {
    const stored = localStorage.getItem(AUTH_STORAGE_KEY);
    if (stored) {
        const { token } = JSON.parse(stored);
        if (token) {
            if (isTokenExpired(token)) {
                localStorage.removeItem(AUTH_STORAGE_KEY);
            } else {
                config.headers.Authorization = `Bearer ${token}`;
            }
        }
    }
    return config;
});

API.interceptors.response.use(
    (response) => response,
    (error) => {
        if (error.response?.status === 401) {
            localStorage.removeItem(AUTH_STORAGE_KEY);
        }
        return Promise.reject(error);
    }
);

export default API;

export const registerUser = (username, email, password) =>
    API.post('/auth/register', { username, email, password });

export const loginUser = (username, password) =>
    API.post('/auth/login', { username, password });


export const getMyProfile = () => API.get('/profile/me');
export const getMyHistory = (type) => API.get('/profile/history', { params: type ? { type } : {} });
export const getMyReviews = () => API.get('/profile/reviews');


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

export const getPlantsBySymptomAndDisease = (symptom, disease) =>
    API.get('/plants/by-symptom-disease', { params: { symptom, disease } })

export const getPlantsByConservationStatus = (status) =>
    API.get(`/plants/by-conservation-status/${status}`)

export const getToxicPlants = () =>
    API.get('/plants/toxic')


export const getAllDiseases = () => API.get('/plants/diseases')
export const getAllSymptoms = () => API.get('/plants/symptoms')
export const getAllProperties = () => API.get('/plants/properties')


export const getReviews = (plantName) =>
    API.get(`/reviews/${plantName}`);


export const addReview = (plantName, comment, rating) =>
    API.post(`/reviews/${encodeURIComponent(plantName)}`, null, {
        params: { comment, rating }
    });

export const getAverageRating = (plantName) =>
    API.get(`/reviews/${plantName}/rating`);


export const agentSearch = (type, value) =>
    API.get(`/agents/search?type=${type}&value=${value}`);
export const agentRecommend = (symptom) =>
    API.get(`/agents/recommend?symptom=${symptom}`);

export const addPlant = (payload) =>
    API.post('/agents/ontology/add', payload);

export const deletePlant = (plantName) =>
    API.delete(`/agents/ontology/delete/${encodeURIComponent(plantName)}`);

export const getOntologyAuditLog = () =>
    API.get('/agents/ontology/audit');

export const getPropertyOptions = () => API.get('/ontology/options/properties');
export const getDiseaseOptions = () => API.get('/ontology/options/diseases');
export const getSymptomOptions = () => API.get('/ontology/options/symptoms');
export const getPreparationOptions = () => API.get('/ontology/options/preparations');
export const getCompoundOptions = () => API.get('/ontology/options/compounds');
export const getPlantPartOptions = () => API.get('/ontology/options/plant-parts');
export const getConservationStatusOptions = () => API.get('/ontology/options/conservation-statuses');
export const getRegionOptions = () => API.get('/ontology/options/regions');
export const getHabitatOptions = () => API.get('/ontology/options/habitats');




