package com.candor.bp.shared.rpc;

import com.google.gwt.user.client.rpc.RemoteService;
import com.google.gwt.user.client.rpc.RemoteServiceRelativePath;

@RemoteServiceRelativePath("rpc/PlacesService")
public interface PlacesService extends RemoteService {
    String hello(String name);
}
