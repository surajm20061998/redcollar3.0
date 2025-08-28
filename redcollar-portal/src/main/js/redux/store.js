import { configureStore } from '@reduxjs/toolkit';

//import allReducers from './AllReducers';
import { rolesReducer } from '../components/role/rolesSlice';

export default configureStore({
    reducer: {
        roles: rolesReducer,
        //allReducers: allReducers
    },
})