package com.example.attendance;

import com.vaadin.flow.server.VaadinSession;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

@Service
public class AuthService implements CommandLineRunner {
    public static final String SESSION_USER = "attendance.username";
    public static final String SESSION_ROLE = "attendance.role";
    private final UserAccountRepository repository;
    public AuthService(UserAccountRepository repository){this.repository=repository;}

    @Override public void run(String... args) {
        // Set APP_ADMIN_USERNAME and APP_ADMIN_PASSWORD in the environment before first startup.
        String username = System.getenv("APP_ADMIN_USERNAME");
        String password = System.getenv("APP_ADMIN_PASSWORD");
        if (username != null && !username.isBlank() && password != null && password.length() >= 12) {
            createIfMissing(username.trim(), password, "ADMIN");
        }
    }
    private void createIfMissing(String username,String password,String role){
        if(!repository.existsByUsernameIgnoreCase(username)) repository.save(new UserAccount(username,hash(password),role));
    }
    public boolean login(String username,String password){
        if(username==null || password==null) return false;
        return repository.findByUsernameIgnoreCase(username.trim()).filter(UserAccount::isEnabled)
                .filter(a -> verify(password,a.getPasswordHash())).map(a -> {
                    VaadinSession.getCurrent().setAttribute(SESSION_USER,a.getUsername());
                    VaadinSession.getCurrent().setAttribute(SESSION_ROLE,a.getRole()); return true;
                }).orElse(false);
    }
    public void logout(){ if(VaadinSession.getCurrent()!=null){VaadinSession.getCurrent().setAttribute(SESSION_USER,null);VaadinSession.getCurrent().setAttribute(SESSION_ROLE,null);} }
    public String currentUsername(){return VaadinSession.getCurrent()==null?null:(String)VaadinSession.getCurrent().getAttribute(SESSION_USER);}
    public String currentRole(){return VaadinSession.getCurrent()==null?null:(String)VaadinSession.getCurrent().getAttribute(SESSION_ROLE);}
    public boolean isLoggedIn(){return currentUsername()!=null;}
    public boolean isAdmin(){return "ADMIN".equals(currentRole());}
    public UserAccount createAccount(String username,String password,String role){
        String u=username==null?"":username.trim();
        if(u.length()<3) throw new IllegalArgumentException("Username must contain at least 3 characters.");
        if(password==null || password.length()<8) throw new IllegalArgumentException("Password must contain at least 8 characters.");
        if(!"ADMIN".equals(role) && !"FACULTY".equals(role) && !"STUDENT".equals(role)) throw new IllegalArgumentException("Choose a valid role.");
        if(repository.existsByUsernameIgnoreCase(u)) throw new IllegalArgumentException("That username already exists.");
        return repository.save(new UserAccount(u,hash(password),role));
    }
    public UserAccount findAccount(String username){return repository.findByUsernameIgnoreCase(username).orElse(null);}
    public java.util.List<UserAccount> getAccounts(){return repository.findAll();}
    public void setEnabled(Long id,boolean enabled){UserAccount a=repository.findById(id).orElseThrow();a.setEnabled(enabled);repository.save(a);}
    private String hash(String password){
        try { byte[] salt=new byte[16]; new SecureRandom().nextBytes(salt); PBEKeySpec spec=new PBEKeySpec(password.toCharArray(),salt,120000,256); byte[] key=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); return "pbkdf2$120000$"+Base64.getEncoder().encodeToString(salt)+"$"+Base64.getEncoder().encodeToString(key); }
        catch(Exception e){throw new IllegalStateException("Password hashing unavailable",e);}
    }
    private boolean verify(String password,String stored){
        try {String[] p=stored.split("\\$"); if(p.length!=4 || !p[0].equals("pbkdf2")) return false; byte[] salt=Base64.getDecoder().decode(p[2]); byte[] expected=Base64.getDecoder().decode(p[3]); PBEKeySpec spec=new PBEKeySpec(password.toCharArray(),salt,Integer.parseInt(p[1]),expected.length*8); byte[] actual=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); return MessageDigest.isEqual(expected,actual);}
        catch(Exception e){return false;}
    }
}
