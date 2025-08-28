import React from 'react';
import {
    Route,
    RouterProvider,
    createBrowserRouter,
    createRoutesFromElements,
} from "react-router-dom";

import RootLayout from "./components/layout/RootLayout";
import Home from "./components/home/Home";
import RoleListing from "./components/role/RoleListing";


const router = createBrowserRouter(
    createRoutesFromElements(
        <Route path='/' element={<RootLayout />}>
            <Route index element={<Home />} />
            <Route path='/rolelist' element={<RoleListing />} />
        </Route>
    )
);

export default function Navigation() {
    return (
        <>
            <RouterProvider router={router} />
        </>
    );
}