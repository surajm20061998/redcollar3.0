const axios = require('axios');
import { createBaseRequest } from '../../api/appURL';

export const getAllUsersListings = () => {
    return createBaseRequest().get("users/all-users");
}