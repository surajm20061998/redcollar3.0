import React, { useEffect, useState } from "react";
import { Col, Row, Button, Card, ListGroup, Container } from "react-bootstrap";

import "../../assets/images/manufacturing_1.jpg";
import "../../assets/images/manufacturing_2.jpg";



const Home = () => {
    return (
        <Container className='home-container mt-5'>
            <Row>
                <Col md={6} className='mb-3'>
                    <Card>
                        <Card.Img
                            variant='top'
                            src='/assets/images/manufacturing_1.jpg'
                            alt='About Us'
                            className='hero-image'
                        />
                        <Card.Body>
                            <h2 className='text-info'>Who We Are</h2>
                            <Card.Title>Manufacturer of Custom Suits</Card.Title>
                            <Card.Text>
                                RedCollar Portal - add description of who RedCollar is
                            </Card.Text>
                            <Button variant='outline-info'>More Details</Button>
                        </Card.Body>
                    </Card>
                </Col>
                <Col md={6} className='mb-3'>
                    <Card className='service-card'>
                    <Card.Img
                            variant='top'
                            src='/assets/images/manufacturing_2.jpg'
                            alt='About Us'
                            className='hero-image'
                        />
                        <Card.Body>
                            <h2 className='text-info'>Our Services</h2>
                            <Card.Title>Benefits:
                            </Card.Title>
                            {/* <ListGroup className='services-list'>
                                <ListGroup.Item> Service 1 - add description
                                </ListGroup.Item>
                                <ListGroup.Item>Service 2 - add description
                                </ListGroup.Item>
                                <ListGroup.Item>Service 3 - add description</ListGroup.Item>
                            </ListGroup> */}
                            <Card.Text className='mt-3'>
                                Add a description of the RedCollar Services
                            </Card.Text>
                            <Button variant='outline-info'>More Details</Button>
                        </Card.Body>
                    </Card>
                </Col>
            </Row>
        </Container>
    );
};

export default Home;