package se.yrgo.services;

import se.yrgo.domain.Call;
import se.yrgo.services.customers.CustomerNotFoundException;

public interface CallHandlingService {
    void recordCall(String customerId, Call callDetails) throws CustomerNotFoundException;
}