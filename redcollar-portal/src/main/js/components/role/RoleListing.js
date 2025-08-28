import React, { useEffect, useState } from 'react';
import { useSelector, useDispatch } from 'react-redux';

import { Col, Container, Row } from "react-bootstrap";
import Table from 'react-bootstrap/Table'

import NoDataAvailable from "../common/NoDataAvailable";
import LoadSpinner from '../common/LoadSpinner';
import { fetchRoles } from './rolesSlice';
import RoleCard from './RoleCard';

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
            <Container>
                <h1>Roles</h1>
                <RoleList roles={rolesData} />
            </Container>
        )
    }
}

function RoleList({ roles }) {
    // const roles = props.roles.map(role =>
    //     <Role key={role._links.self.href} role={role} />
    // );

    return (
        <>
            {roles && roles.length > 0 ? (
                <React.Fragment>
                    <Row className='justify-content-center'>
                        <h2 className='text-center mb-4 mt-4'>List of Roles</h2>
                    </Row>

                    <Row className='justify-content-center'>
                        <Col md={4}>
                            <h5 className='text-center mb-4 mt-4'>ADD SEARCH HERE</h5>
                            {/* <RoleSearch onSearchResult={handleSearchResult} /> */}
                        </Col>
                        <Col md={7}>
                            {roles.map(role =>
                                <RoleCard key={role._links.self.href} role={role} />
                            )}
                        </Col>
                    </Row>
                </React.Fragment>
            ) : (
                <NoDataAvailable
                    dataType={"Role Data"}
                    message={errorMessage}
                />
            )}
        </>
    );
}

export default function RoleListing() {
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