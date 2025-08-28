import React, { useEffect, useState } from 'react';
import { useSelector, useDispatch } from 'react-redux'

import Table from 'react-bootstrap/Table'

import LoadSpinner from '../common/LoadSpinner';
import { fetchRoles } from './rolesSlice';

function RenderRoles(props) {

    const { rolesData } = props;

    if (props.isLoading) {
        return <LoadSpinner />
    }
    if (props.errMess) {
        return (
            <div><h3>An error occurred fetching Roles.</h3></div>
        )
    }
    if (rolesData) {
        return (
            <div>
                <h1>Roles</h1>
                <RoleList roles={rolesData} />
            </div>
        )
    }
}

function RoleList(props) {
    const roles = props.roles.map(role =>
        <Role key={role._links.self.href} role={role} />
    );

    return (
        <Table responsive hover variant="dark">
            <thead>
                <tr>
                    <th>Name</th>
                </tr>
            </thead>
            <tbody>
                {roles}
            </tbody>
        </Table>
    )
}

function Role(props) {
    return (
        <tr>
            <td>{props.role.name}</td>
        </tr>
    )
}

export default function RolesList() {
    const roles = useSelector((state) => state.roles);
    const dispatch = useDispatch();

    useEffect(() => {
        dispatch(fetchRoles());
    }, [dispatch]);

    return (
        <RenderRoles
            rolesData={roles.rolesData}
            isLoading={roles.isLoading}
            errMess={roles.errMess}
        />
    );
} 7