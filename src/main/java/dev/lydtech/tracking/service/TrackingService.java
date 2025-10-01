package dev.lydtech.tracking.service;

import dev.lydtech.dispatch.message.DispatchCompleted;
import dev.lydtech.tracking.enums.Status;
import dev.lydtech.dispatch.message.DispatchPreparing;
import dev.lydtech.dispatch.message.TrackingStatusUpdated;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrackingService {

    public static final String TRACKING_STATUS_TOPIC = "tracking.status";
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void processDispatchPreparing(DispatchPreparing dispatchPreparing) throws Exception {
        log.info("Received dispatch preparing message : " + dispatchPreparing);
        TrackingStatusUpdated trackingStatusEvent = TrackingStatusUpdated.builder()
                .orderId(dispatchPreparing.getOrderId())
                .status(Status.PREPARING)
                .build();

        kafkaTemplate.send(TRACKING_STATUS_TOPIC, trackingStatusEvent).get();
    }

    public void processDispatchCompleted(DispatchCompleted dispatchCompleted) throws Exception {
        log.info("Received dispatched message : " + dispatchCompleted);
        TrackingStatusUpdated trackingStatusEvent = TrackingStatusUpdated.builder()
                .orderId(dispatchCompleted.getOrderId())
                .status(Status.COMPLETED)
                .build();

        kafkaTemplate.send(TRACKING_STATUS_TOPIC, trackingStatusEvent).get();
    }
}
