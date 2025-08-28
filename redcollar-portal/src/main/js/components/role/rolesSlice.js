import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';

import client from '../../client';
import { baseAPI, createBaseRequest } from '../../api/appURL';
import { getAllRoleListings } from './RoleService';

export const fetchRoles = createAsyncThunk(
    'roles/fetchRoles',
    async () => {
        try {
            const response = await client({ method: 'GET', path: '/roles' });
            //const response = await client({ method: 'GET', path: '/api/v1/roles' });
            //const response = await client({ method: 'GET', path: baseAPI + '/roles' });
            const data = response.entity._embedded.roles;
            return data;
        } catch (error) {
            console.error('Error fetching Roles data:', error);
        }
    }
);

export const fetchAllRoles = createAsyncThunk(
    'roles/fetchAllRoles',
    async () => {
        try {
            const response = await getAllRoleListings();
            console.log("The response ", response);
            console.log("The response.data ", response.data);

            const data = response.entity._embedded.roles;

            console.log("The data: ", data);

            return data;
        } catch (error) {
            console.error('Error fetching Roles data:', error);
        }
    }
)

// export const saveRoleList = createAsyncThunk(
//     'roles/saveRoleList',
//     async (payload, { dispatch, getState }) => {
//         setTimeout(() => {
//             const { roles } = getState();
//             dispatch(addRoles(payload));
//         }, 2000);
//     }
// );

const rolesSlice = createSlice({
    name: 'roles',
    initialState: { isLoading: true, errMess: null, rolesData: [] },
    reducers: {
        // addRoles: (state, action) => {
        //     state.rolesArray.push(action.payload);
        // }
    },
    extraReducers: (builder) => {
        builder
            .addCase(fetchRoles.pending, (state) => {
                state.isLoading = true;
            })
            .addCase(fetchRoles.fulfilled, (state, action) => {
                state.isLoading = false;
                state.errMess = null;
                state.rolesData = action.payload;
            })
            .addCase(fetchRoles.rejected, (state, action) => {
                state.isLoading = false;
                state.errMess = action.error
                    ? action.error.messaage
                    : 'Fetch roles failed';
            });
    }
});

//export const { addRoles } = rolesSlice.actions;
export const rolesReducer = rolesSlice.reducer;