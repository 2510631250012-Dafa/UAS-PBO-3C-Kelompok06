package id.kickoff.model;
public class UserSession {
    private final int id; private final String nama,email,role;
    public UserSession(int id,String nama,String email,String role){this.id=id;this.nama=nama;this.email=email;this.role=role;}
    public int getId(){return id;} public String getNama(){return nama;} public String getEmail(){return email;}
    public String getRole(){return role;} public boolean isAdmin(){return "ADMIN".equals(role);}
}
