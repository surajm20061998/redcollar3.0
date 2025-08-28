import React from "react";
import { Col, Card, Button } from "react-bootstrap";

// import UserImage from "../common/UserImage";

const RoleCard = ({ role }) => {
    return (
        <Col key={role.key} className='mb-4 xs={12}'>
            <Card className="text-center">
                <Card.Header>Featured</Card.Header>
                <Card.Body>
                    <Card.Title>{role.name}</Card.Title>
                    <Card.Text>
                        With supporting text below as a natural lead-in to additional content.
                    </Card.Text>
                    <Button variant="primary">Go somewhere</Button>
                </Card.Body>
                <Card.Footer className="text-muted">2 days ago</Card.Footer>
            </Card>
        </Col>
    );
}

export default RoleCard;