package com.example.attendance;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.VaadinSession;

@Route("login") @PageTitle("Sign in | Student Attendance")
public class LoginView extends VerticalLayout {
    public LoginView(AuthService auth){
        setSizeFull(); setAlignItems(Alignment.CENTER); setJustifyContentMode(JustifyContentMode.CENTER);
        getStyle().set("background","linear-gradient(135deg,#0f172a,#1d4ed8)");
        VerticalLayout panel=new VerticalLayout(); panel.setWidth("min(420px, 92vw)"); panel.setPadding(true); panel.setSpacing(true);
        panel.getStyle().set("background","white").set("border-radius","18px").set("box-shadow","0 18px 55px #02061755").set("padding","32px");
        H2 title=new H2("Student Attendance"); title.getStyle().set("color","#12306b").set("margin","0");
        Span subtitle=new Span("Sign in to your secure workspace"); subtitle.getStyle().set("color","#64748b");
        TextField username=new TextField("Username"); username.setWidthFull(); username.setPlaceholder("Enter username");
        PasswordField password=new PasswordField("Password"); password.setWidthFull(); password.setPlaceholder("Enter password");
        Button login=new Button("Sign in",e->{
            if(auth.login(username.getValue(),password.getValue())) getUI().ifPresent(ui->ui.navigate("attendance"));
            else Notification.show("Invalid username/password or account disabled.",3000,Notification.Position.MIDDLE);
        }); login.setWidthFull(); login.getStyle().set("background","#1d4ed8").set("color","white").set("font-weight","600");
        password.addKeyPressListener(com.vaadin.flow.component.Key.ENTER,e->login.click());
        Span hint=new Span("Administrator access is created using the APP_ADMIN_USERNAME and APP_ADMIN_PASSWORD environment settings. Contact your administrator for login details."); hint.getStyle().set("font-size","12px").set("color","#64748b");
        panel.add(new Span("🎓"),title,subtitle,username,password,login,hint); add(panel);
    }
}
