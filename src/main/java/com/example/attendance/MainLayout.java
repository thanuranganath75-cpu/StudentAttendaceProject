package com.example.attendance;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.applayout.AppLayout.Section;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.component.button.Button;

@CssImport("./styles.css")
public class MainLayout extends AppLayout {
    public MainLayout(AuthService auth) {
        if(!auth.isLoggedIn()){getUI().ifPresent(ui->ui.navigate("login"));return;}
        H1 title=new H1("Student Attendance System");
        title.getStyle().set("font-size","20px").set("margin","0").set("font-weight","700").set("color","#12306b");
        addToNavbar(new DrawerToggle(),title);
        Span menuHeading=new Span("MAIN MENU");menuHeading.getStyle().set("font-weight","bold").set("font-size","12px").set("padding","15px").set("color","#64748b");
        SideNav nav=new SideNav();
        if ("STUDENT".equals(auth.currentRole())) nav.addItem(new SideNavItem("My Attendance","mark-attendance"));
        else nav.addItem(new SideNavItem("Dashboard","attendance"));
        if(auth.isAdmin()) { nav.addItem(new SideNavItem("Manage Subjects","subjects")); nav.addItem(new SideNavItem("Student Registration","register")); nav.addItem(new SideNavItem("Manage Accounts","accounts")); }
        if("FACULTY".equals(auth.currentRole())) nav.addItem(new SideNavItem("Mark Attendance","mark-attendance"));
        if(auth.isAdmin()) nav.addItem(new SideNavItem("Attendance Reports","reports"));
        nav.addItem(new SideNavItem("Timetable","timetable"));
        Button logout=new Button("Sign out",e->{auth.logout();getUI().ifPresent(ui->ui.navigate("login"));});
        Span user=new Span(auth.currentUsername()+" · "+auth.currentRole());user.getStyle().set("font-size","12px").set("color","#64748b");
        VerticalLayout sidebar=new VerticalLayout(menuHeading,nav,user,logout);sidebar.setPadding(true);sidebar.setSpacing(true);sidebar.setSizeFull();addToDrawer(sidebar);
        setPrimarySection(Section.DRAWER);
    }
}
