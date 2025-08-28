import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';

import client from '../../client';
//import { baseAPI } from '../../api/appURL';
// import { baseAPI, createBaseRequest } from '../../api/appURL';
import { getAllUsersListings } from './UserService';

export const fetchUsers = createAsyncThunk(
    'users/fetchUsers',
    async () => {

        console.log("I AM HERE (0)");

        try {

            console.log("I AM HERE (1)");

            const response = await client({ method: 'GET', path: '/api/v1/users' });

            console.log("RESPONSE: ", response);

            //const response = await client({ method: 'GET', path: baseAPI + '/users' });
            const data = response.entity._embedded.users;

            console.log("DATA: ", data);

            return data;
        } catch (error) {
            console.log("I AM HERE (2)");
            console.error('Error fetching Users data:', error);
        }
    }
);

export const fetchAllUsers = createAsyncThunk(
    'users/fetchAllUsers',
    async () => {
        try {
            const response = await getAllUsersListings();
            console.log("The response ", response);
            console.log("The response.data ", response.data);

            const data = response.entity._embedded.users;

            console.log("The data: ", data);

            return data;
        } catch (error) {
            console.error('Error fetching Users data:', error);
        }
    }
)


const usersSlice = createSlice({
    name: 'users',
    initialState: { isLoading: true, errMess: null, usersData: [] },
    reducers: {
    },
    extraReducers: (builder) => {
        builder
            .addCase(fetchAllUsers.pending, (state) => {
                state.isLoading = true;
            })
            .addCase(fetchAllUsers.fulfilled, (state, action) => {
                state.isLoading = false;
                state.errMess = null;
                state.usersData = action.payload;
            })
            .addCase(fetchAllUsers.rejected, (state, action) => {
                state.isLoading = false;
                state.errMess = action.error
                    ? action.error.messaage
                    : 'Fetch users failed';
            });
    }
});

export const usersReducer = usersSlice.reducer;