/* FILE: cafe/management/system/model/Akun.java */
package cafe.management.system.model;

import java.io.Serializable;

public class Akun implements Serializable {

    private String name;
    private String username;
    private String mobilePhone;
    private String address;
    private String password;
    private String securityQuestion;
    private String answer;
    
    // Tambahan kolom role (sesuai update terakhir untuk login Admin/Kasir)
    private String role; 

    // Konstruktor Kosong
    public Akun() {
    }

    // Konstruktor Sederhana (Login)
    public Akun(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Konstruktor Lengkap
    public Akun(String name, String username, String mobilePhone, String address, String password, String securityQuestion, String answer, String role) {
        this.name = name;
        this.username = username;
        this.mobilePhone = mobilePhone;
        this.address = address;
        this.password = password;
        this.securityQuestion = securityQuestion;
        this.answer = answer;
        this.role = role;
    }

    // --- GETTER & SETTER ---

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getMobilePhone() {
        return mobilePhone;
    }

    public void setMobilePhone(String mobilePhone) {
        this.mobilePhone = mobilePhone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getSecurityQuestion() {
        return securityQuestion;
    }

    public void setSecurityQuestion(String securityQuestion) {
        this.securityQuestion = securityQuestion;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (username != null ? username.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Akun)) {
            return false;
        }
        Akun other = (Akun) object;
        return (this.username != null || other.username == null) && (this.username == null || this.username.equals(other.username));
    }

    @Override
    public String toString() {
        return "Akun{" + "username=" + username + ", role=" + role + '}';
    }
}