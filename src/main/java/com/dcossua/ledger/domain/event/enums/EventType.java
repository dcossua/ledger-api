package com.dcossua.ledger.domain.event.enums;

public enum EventType {

    TRANSFER_COMPLETED(AggregateType.TRANSFER);

    private final AggregateType aggregateType;

    EventType(AggregateType aggregateType) {
        this.aggregateType = aggregateType;
    }

    public AggregateType aggregateType() {
        return aggregateType;
    }
}