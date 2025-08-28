package com.redcollar.gateway.config;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.InfluxDBClientFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InfluxDbConfig {
    @Bean
    public InfluxDBClient influxDBClient(InfluxDbProperties props) {
        return InfluxDBClientFactory.create(
                props.getUrl(),
                props.getToken().toCharArray(),
                props.getOrg(),
                props.getBucket()
        );
    }
}