import React, { useEffect, useState } from 'react';
import { useSelector, useDispatch } from 'react-redux'

import Table from 'react-bootstrap/Table'

import LoadSpinner from '../common/LoadSpinner';
import { fetchUsers } from './usersSlice';

function RenderUsers(props) {

    const { usersData } = props;

    if (props.isLoading) {
        return <LoadSpinner />
    }
    if (props.errMess) {
        return (
            <div><h3>An error occurred fetching Users.</h3></div>
        )
    }
    if (usersData) {
        return (
            <div>
                <h1>Users</h1>
                <UserList users={usersData} />
            </div>
        )
    }
}

function UserList(props) {
    const users = props.users.map(user =>
        <User key={user._links.self.href} user={user} />
    );

    return (
        <Table responsive hover variant="dark">
            <thead>
                <tr>
                    <th>Name</th>
                </tr>
            </thead>
            <tbody>
                {users}
            </tbody>
        </Table>
    )
}

function User(props) {
    return (
        <tr>
            <td>{props.user.firstname}</td>
        </tr>
    )
}

export default function UsersList() {
    const users = useSelector((state) => state.users);

    console.log("USERS: " + users);

    const dispatch = useDispatch();

    useEffect(() => {
        //dispatch(fetchUsers());
        dispatch(fetchAllUsers());
    }, [dispatch]);

    return (
        <RenderUsers
            usersData={users.usersData}
            isLoading={users.isLoading}
            errMess={users.errMess}
        />
    );
} 7