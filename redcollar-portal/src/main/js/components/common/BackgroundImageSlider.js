import React, { useState } from "react";
// import bgimg1 from "../../assets/images/bgimg1.jpeg";
// import bgimg2 from "../../assets/images/bgimg1.jpeg";
// import bgimg3 from "../../assets/images/bgimg1.jpeg";

import "../../assets/images/manufacturing_slide_1.jpg";
import "../../assets/images/manufacturing_slide_2.jpg";
import "../../assets/images/manufacturing_slide_3.jpg";

import { Carousel } from "react-bootstrap";

const BackgroundImageSlider = () => {
    //const backgrounds = [bgimg1, bgimg2, bgimg3];
    const bgimg1 = '/assets/images/manufacturing_slide_1.jpg';
    const bgimg2 = '/assets/images/manufacturing_slide_2.jpg';
    const bgimg3 = '/assets/images/manufacturing_slide_3.jpg';
    const backgrounds = [bgimg1, bgimg2, bgimg3];
    const [index, setIndex] = useState(0);

    const handleSelect = (selectedIndex) => {
        setIndex(selectedIndex);
    };

    return (
        <div className='background-slider'>
            <Carousel activeIndex={index} onSelect={handleSelect} interval={20000}>
                {backgrounds.map((background, idx) => (
                    <Carousel.Item key={idx}>
                        <img
                            className='d-block w-100'
                            src={background}
                            alt={`Slide ${idx}`}
                        />
                    </Carousel.Item>
                ))}
            </Carousel>
        </div>
    );
};

export default BackgroundImageSlider;
