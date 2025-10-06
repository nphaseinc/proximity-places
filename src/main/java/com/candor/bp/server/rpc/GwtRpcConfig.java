package com.candor.bp.server.rpc;

import jakarta.servlet.Servlet;
import jakarta.servlet.http.HttpServlet;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.google.gwt.user.server.rpc.RemoteServiceServlet;

@Configuration
public class GwtRpcConfig {

    @Bean
    public ServletRegistrationBean<Servlet> placesServiceServlet(PlacesServiceImpl impl) {
        return new ServletRegistrationBean<Servlet>((Servlet) impl, "/rpc/PlacesService");
    }
}
