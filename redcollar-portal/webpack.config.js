'use strict';

var path = require('path');
const autoprefixer = require('autoprefixer')

module.exports = {
    entry: './src/main/js/index.js',
    devtool: 'source-map',
    cache: true,
    mode: 'development',
    resolve: {
        alias: {
            'stompjs': __dirname + '/node_modules' + '/stompjs/lib/stomp.js',
        }
    },
    output: {
        path: __dirname,
        filename: './src/main/resources/static/built/bundle.js'
    },
    module: {
        rules: [
            {
                test: /\.jsx?$/,
                use: ['babel-loader'],
                type: 'javascript/auto'
            },
            {
                test: /\.css$/i,
                use: [
                    {
                        // Adds CSS to the DOM by injecting a `<style>` tag
                        loader: 'style-loader'
                    },
                    {
                        // Interprets `@import` and `url()` like `import/require()` and will resolve them
                        loader: 'css-loader'
                    },
                    {
                        // Loader for webpack to process CSS with PostCSS
                        loader: 'postcss-loader',
                        options: {
                            postcssOptions: {
                                plugins: [
                                    autoprefixer
                                ]
                            }
                        }
                    },
                ],
            },
            {
                test: /\.(png|jpg|jpeg|gif|json|xml|ico|svg)$/,
                use: [{
                    loader: 'file-loader',
                    options: {
                        name: '[name].[ext]',
                        outputPath: 'assets/',
                        publicPath: '/'
                    }
                }]
            }

        ]
    },
    externals: {
        // global app config object
        config: JSON.stringify({
            apiUrl: 'http://localhost:8081',
            assetsUrl: 'http://localhost:8081/assets/',
            uploadsUrl: 'http://localhost:8081/assets/uploads',
        }),
    },
};
