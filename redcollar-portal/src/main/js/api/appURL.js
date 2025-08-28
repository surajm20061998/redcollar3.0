import axios from "axios";

export const baseAPI = "/api/v1";

export const apiURL = axios.create({
    baseURL: "http://127.0.0.1:8081",
    //baseURL: "http://127.0.0.1:8081/api/v1",
});

// export const apiURL = axios.create({
//     baseURL: "http://localhost:8080/api/v1",
// });

export function createBaseRequest() {
    //const authHeader = getAuthHeader();
    return axios.create({
        baseURL: "http://127.0.0.1:8081",
        //baseURL: "http://127.0.0.1:8081/api/v1",
        // headers: {
        //     "Content-type": "application/json"
        // }
    });
}