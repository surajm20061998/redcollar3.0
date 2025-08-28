package com.redcollar.gateway.plugin.timeseries;

import com.redcollar.gateway.plugin.Plugin;
import com.redcollar.gateway.plugin.context.TaskContext;
import com.redcollar.gateway.plugin.context.PluginResult;
import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.write.Point;
//import com.influxdb.client.write.WritePrecision;
import com.influxdb.client.domain.WritePrecision;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@ConditionalOnProperty(prefix = "influxdb", name = "enabled", havingValue = "true")
public class InfluxDbPlugin implements Plugin {
    private final InfluxDBClient influxDBClient;

    public InfluxDbPlugin(InfluxDBClient influxDBClient) {
        this.influxDBClient = influxDBClient;
    }

    @Override
    public boolean supports(TaskContext context) {
        // Only log events with valid taskType (not null or empty)
        return context.getTaskType() != null && !context.getTaskType().trim().isEmpty();
    }

    @Override
    public PluginResult analyze(TaskContext context) {
        Point point = Point.measurement("tasks")
                .addTag("orderId", context.getOrderId())
                .addField("taskType", context.getTaskType())
                .time(context.getTimestamp(), WritePrecision.MS);
        influxDBClient.getWriteApiBlocking().writePoint(point);
        return new PluginResult(
                context.getOrderId(),
                "InfluxDbPlugin",
                "LOGGED",
                0.0,
                Instant.now(),
                "Logged to InfluxDB"
        );
    }
}