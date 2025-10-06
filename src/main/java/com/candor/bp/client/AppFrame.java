/**
 *
 */
package com.candor.bp.client;

import java.util.logging.Level;

import com.candor.bp.client.event.ViewPlacesMapEvent;
import com.candor.bp.client.gin.AppGinjector;
import com.candor.bp.client.util.ClientLoggingUtils;
import com.candor.bp.client.view.PlacesView;
import com.google.gwt.core.client.GWT;
import com.google.gwt.core.client.RunAsyncCallback;
import com.google.gwt.dom.client.Style;
import com.google.gwt.event.logical.shared.ValueChangeEvent;
import com.google.gwt.uibinder.client.UiBinder;
import com.google.gwt.uibinder.client.UiConstructor;
import com.google.gwt.uibinder.client.UiField;
import com.google.gwt.user.client.History;
import com.google.gwt.user.client.ui.*;
import com.google.inject.Inject;

import com.candor.bp.shared.rpc.PlacesService;
import com.candor.bp.shared.rpc.PlacesServiceAsync;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.rpc.ServiceDefTarget;

/**
 * Application main screen/socket/framework/skeleton/controller - all-in-one.
 *
 * @author bp
 *
 */
public class AppFrame extends ResizeComposite {

    private static AppFrameUiBinder uiBinder = GWT.create(AppFrameUiBinder.class);

    interface AppFrameUiBinder extends UiBinder<Widget, AppFrame> {
    }

    @UiField
    SimpleLayoutPanel root;

    private final SimpleLayoutPanel context = new SimpleLayoutPanel();
    private final HTML helloMessage = new HTML();

    @Inject
    @UiConstructor
    public AppFrame() {
        initWidget(uiBinder.createAndBindUi(this));

        // DockLayoutPanel participates in the RequiresResize chain
        DockLayoutPanel chrome = new DockLayoutPanel(Style.Unit.PX);
        helloMessage.getElement().getStyle().setPadding(8, Style.Unit.PX);

        // fixed header height (tweak as you like)
        chrome.addNorth(helloMessage, 40);

        // center fills remaining space
        chrome.add(context);

        // wrapped widget (root) is SimpleLayoutPanel → ok for ResizeComposite
        root.setWidget(chrome);

        bind();
    }

    /*
     * Do binding.
     */
    public void bind() {
        // handle bus events
        addEventBusHandlers();

        // add {@link History} events handler
        History.addValueChangeHandler(event -> onHistoryEvent(event));

        // do {@link History} initialization
        History.fireCurrentHistoryState();

        showHelloFromServer();
    }

    /**
     * Handle {@link History} events and navigation.
     */
    public void onHistoryEvent(ValueChangeEvent<String> event) {
        /* Render {@link CityView} */
        if (Token.CITY.equals(History.getToken()) || History.getToken().isEmpty()) {
            /*
             * Code Splitting performance driven choice
             */
            GWT.runAsync(new RunAsyncCallback() {

                @Override
                public void onSuccess() {
                    AppGinjector.INSTANCE.getCityPresenter().go(context);
                }

                @Override
                public void onFailure(Throwable reason) {
                    ClientLoggingUtils.logToConsole(Level.SEVERE, reason.getMessage());
                }
            });

            // sync default view with {@link History} iff necessary
            if (History.getToken().isEmpty()) {
                History.newItem(Token.CITY, false);
            }

        }
        /* Render {@link PlacesView} */
        else if (History.getToken().startsWith(Token.PLACES)) {
            /*
             * Code Splitting performance driven choice
             */
            GWT.runAsync(new RunAsyncCallback() {

                @Override
                public void onSuccess() {
                    try {
                        AppGinjector.INSTANCE.getPlacesFactory().build(History.getToken().split("cityid=")[1].trim()).go(context);
                    } catch (Exception e) {
                        ClientLoggingUtils.logToConsole(Level.SEVERE, e.getMessage());
                    }
                }

                @Override
                public void onFailure(Throwable reason) {
                    ClientLoggingUtils.logToConsole(Level.SEVERE, reason.getMessage());
                }
            });

        }
        /* Render {@link PlaceDetailsView} */
        else if (Token.PLACE_DETAILS.equals(History.getToken())) {
            /*
             * Code Splitting performance driven choice
             */
            GWT.runAsync(new RunAsyncCallback() {

                @Override
                public void onSuccess() {
                    AppGinjector.INSTANCE.getPlaceDetailsPresenter().go(context);
                }

                @Override
                public void onFailure(Throwable reason) {
                    ClientLoggingUtils.logToConsole(Level.SEVERE, reason.getMessage());
                }
            });

        }
        /* Render 'Resource not available' */
        else if (!History.getToken().isEmpty()) {
            context.setWidget(new HTML("<h2 style='text-align: center;'>" + AppGinjector.INSTANCE.getConstants().resourceNotAvailable() + "</h2>"));
        }
    }

    /**
     * Register handlers on the BUS
     */
    private void addEventBusHandlers() {

        AppGinjector.INSTANCE.getEventBus().addHandlerToSource(ViewPlacesMapEvent.TYPE, PlacesView.class, event -> {
            // show {@link PlacesMapView]
        });

    }

    private void showHelloFromServer() {
        PlacesServiceAsync svc = GWT.create(PlacesService.class);
        ServiceDefTarget t = (ServiceDefTarget) svc;
        t.setServiceEntryPoint(GWT.getHostPageBaseURL() + "rpc/PlacesService");

        svc.hello("Proximity Places", new AsyncCallback<String>() {
            @Override
            public void onFailure(Throwable caught) {
                helloMessage.setHTML("<div style='color:#b00;padding:8px'>RPC failed: "
                        + caught.getMessage() + "</div>");
            }

            @Override
            public void onSuccess(String result) {
                helloMessage.setHTML("<div style='padding:8px'>" + result + "</div>");
            }
        });
    }


}
