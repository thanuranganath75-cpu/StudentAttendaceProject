package com.example.attendance;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;

@Route("")
public class StartView extends Div implements BeforeEnterObserver {
    private final AuthService auth;
    public StartView(AuthService auth) { this.auth = auth; }
    @Override public void beforeEnter(BeforeEnterEvent event) {
        event.forwardTo(auth.isLoggedIn() ? "attendance" : "login");
    }
}
