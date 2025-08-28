import React from 'react';
import { Navbar, Container, Nav, NavDropdown } from "react-bootstrap";
import { Link } from "react-router-dom";

//function Header() {
const Header = () => {
    return (
        <Navbar expand="lg" sticky='top' className="nav-bg">
            <Container>
                <Navbar.Brand to={"/"} as={Link} className='nav-home'>
                    RedCollar
                </Navbar.Brand>
                <Navbar.Toggle aria-controls='responsive-navbar-nav' />
                <Navbar.Collapse id="basic-navbar-nav">
                    <Nav className="me-auto">
                        <Nav.Link to={"/"}>Home</Nav.Link>
                        {/* <Nav.Link to={"/rolelist"} as={Link}>Roles</Nav.Link> */}
                        <NavDropdown title="Dropdown" id="basic-nav-dropdown" className="nav-bg">
                            <NavDropdown.Item to="/rolelist" as={Link} className="nav-bg nav-link">Roles</NavDropdown.Item>
                        </NavDropdown>
                    </Nav>
                </Navbar.Collapse>
            </Container>
        </Navbar>
    );
}

export default Header;