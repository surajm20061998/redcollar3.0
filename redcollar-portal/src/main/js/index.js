import React from 'react';
//import ReactDOM from 'react-dom';
import { createRoot } from 'react-dom/client';
import { Provider } from 'react-redux';
import './index.css';
// import 'jquery/dist/jquery.js';
// import 'popper.js/dist/umd/popper.js';
// import 'bootstrap/dist/js/bootstrap.js';
// import 'bootstrap/dist/css/bootstrap.min.css';

import App from './App';
import store from './redux/store';

const root = createRoot(document.getElementById('react'));
root.render(
    <Provider store={store}>
        <App />
    </Provider>
);