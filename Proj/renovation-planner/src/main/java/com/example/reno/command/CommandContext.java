package com.example.reno.command;

import com.example.reno.dto.RenovationRequest;
import com.example.reno.service.RenovationService;

// tot ce are nevoie o comanda ca sa ruleze: receiver-ul (service-ul) si parametrii din request
public class CommandContext {
    private final RenovationService service;
    private final Long id;
    private final RenovationRequest request;

    public CommandContext(RenovationService service) {
        this(service, null, null);
    }

    public CommandContext(RenovationService service, Long id) {
        this(service, id, null);
    }

    public CommandContext(RenovationService service, RenovationRequest request) {
        this(service, null, request);
    }

    public CommandContext(RenovationService service, Long id, RenovationRequest request) {
        this.service = service;
        this.id = id;
        this.request = request;
    }

    public RenovationService getService() {
        return service;
    }

    public Long getId() {
        return id;
    }

    public RenovationRequest getRequest() {
        return request;
    }
}
