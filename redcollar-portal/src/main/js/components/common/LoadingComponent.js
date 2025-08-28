import React from 'react';
import Spinner from 'react-bootstrap/Spinner';

/* This spinner is not being used - compare it to LoadSpinner.js */

function Loading() {
    return (
        <Spinner animation="border" role="status">
            <span className="visually-hidden">Loading...</span>
        </Spinner>
    );
}

export default Loading;