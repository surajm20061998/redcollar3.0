import React from "react";
import { Outlet } from "react-router-dom";
import BackgroundImageSlider from "../common/BackgroundImageSlider";
import Header from "../toolbar/Header";

const RootLayout = () => {
    return (
        <main>
            <Header />
            <BackgroundImageSlider />
            <div>
                <Outlet />
            </div>
        </main>
    );
};

export default RootLayout;
