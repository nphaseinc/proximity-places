package com.candor.bp.shared.rpc;

import com.google.gwt.user.client.rpc.AsyncCallback;

public interface PlacesServiceAsync {
    void hello(String name, AsyncCallback<String> callback);
}
