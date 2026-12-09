package com.stdevsec.servicehub.ticket;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TicketStatusTest {

    @ParameterizedTest
    @CsvSource({
            "OPEN, IN_PROGRESS, true",
            "OPEN, CLOSED, false",
            "IN_PROGRESS, RESOLVED, true",
            "IN_PROGRESS, OPEN, false",
            "RESOLVED, IN_PROGRESS, true",
            "RESOLVED, CLOSED, true",
            "CLOSED, OPEN, false"
    })
    void soloPermiteCambiosValidos(TicketStatus actual, TicketStatus siguiente, boolean permitido) {
        assertEquals(permitido, actual.canChangeTo(siguiente));
    }
}
