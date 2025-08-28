const axios = require('axios');
import { createBaseRequest } from '../../api/appURL';

export const getAllRoleListings = () => {
    return createBaseRequest().get("/roles");
}