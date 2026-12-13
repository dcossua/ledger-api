package com.dcossua.ledger.application.port;

import com.dcossua.ledger.domain.event.TransferCompletedEvent;

public interface TransferEventPublisher {

    void publish(TransferCompletedEvent event);
}