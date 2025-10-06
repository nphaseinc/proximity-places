package com.candor.bp.server.rpc;

import com.candor.bp.shared.rpc.PlacesService;
import com.google.gwt.user.server.rpc.jakarta.RemoteServiceServlet;
import org.springframework.stereotype.Service;

@Service
public class PlacesServiceImpl extends RemoteServiceServlet implements PlacesService {

    @Override
    public String hello(String name) {
        return "Hello from Spring Boot, " + (name == null ? "friend" : name) + "!";
    }
}
