import React from 'react';
import './App.css';
import "bootstrap/dist/css/bootstrap.min.css";

import Navigation from './Navigation';
//import RolesList from './components/role/RolesListing';


export default function App() {

    return (
        <main className=''>
            <Navigation />
            {/* <RolesList /> */}
        </main>
    );
}