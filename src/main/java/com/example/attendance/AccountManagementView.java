package com.example.attendance;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.*;
import java.util.List;

@Route(value="accounts",layout=MainLayout.class) @PageTitle("Manage Accounts")
public class AccountManagementView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthService auth; private final Grid<UserAccount> grid=new Grid<>(UserAccount.class,false);
    public AccountManagementView(AuthService auth){this.auth=auth;setSizeFull();setPadding(true);setSpacing(true);
        H1 heading=new H1("Manage Admin & Faculty Accounts");
        TextField username=new TextField("Username"); PasswordField password=new PasswordField("Temporary password");
        ComboBox<String> role=new ComboBox<>("Role"); role.setItems("ADMIN","FACULTY"); role.setValue("FACULTY");
        Button create=new Button("Create account",e->{try{auth.createAccount(username.getValue(),password.getValue(),role.getValue());Notification.show("Account created successfully");username.clear();password.clear();refresh();}catch(Exception ex){Notification.show(ex.getMessage());}});
        HorizontalLayout form=new HorizontalLayout(username,password,role,create);form.setAlignItems(Alignment.END);form.setFlexGrow(1,username,password);
        grid.addColumn(UserAccount::getUsername).setHeader("Username");grid.addColumn(UserAccount::getRole).setHeader("Role");grid.addColumn(a->a.isEnabled()?"Active":"Disabled").setHeader("Status");
        grid.addComponentColumn(a->new Button(a.isEnabled()?"Disable":"Enable",e->{if(a.getUsername().equalsIgnoreCase(auth.currentUsername())){Notification.show("You cannot disable your own active account.");return;}auth.setEnabled(a.getId(),!a.isEnabled());refresh();})).setHeader("Action");grid.setWidthFull();
        add(heading,new com.vaadin.flow.component.html.Paragraph("Create separate faculty logins and additional administrator accounts. Passwords are stored as salted PBKDF2 hashes."),form,grid);refresh();
    }
    private void refresh(){grid.setItems(auth.getAccounts());}
    @Override public void beforeEnter(BeforeEnterEvent event){if(!auth.isLoggedIn())event.forwardTo(LoginView.class);else if(!auth.isAdmin())event.forwardTo("attendance");}
}
