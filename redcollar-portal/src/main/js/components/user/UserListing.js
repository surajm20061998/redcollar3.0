import React, { useEffect, useState } from 'react';
import { useSelector, useDispatch } from 'react-redux'
import { Col, Container, Row } from "react-bootstrap";

import NoDataAvailable from "../common/NoDataAvailable";
import LoadSpinner from '../common/LoadSpinner';
import { fetchUsers } from './usersSlice';
import UserCard from './UserCard';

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
            <Container>
                <h1>Users</h1>
                <UserList users={usersData} />
            </Container>
        )
    }
}

function UserList({ users }) {
    return (
        <>
            {users && users.length > 0 ? (
                <React.Fragment>
                    <Row className='justify-content-center'>
                        <h2 className='text-center mb-4 mt-4'>List of Users</h2>
                    </Row>

                    <Row className='justify-content-center'>
                        <Col md={4}>
                            <h5 className='text-center mb-4 mt-4'>ADD SEARCH HERE</h5>
                            {/* <UserSearch onSearchResult={handleSearchResult} /> */}
                        </Col>
                        <Col md={7}>
                            {users.map(user =>
                                <UserCard key={user._links.self.href} user={user} />
                            )}
                        </Col>
                    </Row>
                </React.Fragment>
            ) : (
                <NoDataAvailable
                    dataType={"User Data"}
                    message={errorMessage}
                />
            )}
        </>
    );
}

export default function UserListing() {
    const users = useSelector((state) => state.users);
    console.log("USERS: ", users);
    const dispatch = useDispatch();

    useEffect(() => {
        dispatch(fetchUsers());
    }, [dispatch]);

    return (
        <RenderUsers
            usersData={users.usersData}
            isLoading={users.isLoading}
            errMess={users.errMess}
        />
    );
} 7