const { combineReducers } = require("redux");

import { rolesReducer } from '../components/role/rolesSlice';

const allReducers = combineReducers({
    roles: rolesReducer
});

export default allReducers;

