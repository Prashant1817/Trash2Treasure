package rule.breaker;

import android.content.Context;
import android.content.SharedPreferences;

public class UserSession {

    Context context;

    private String name;
    private String email;
    private String password;
    private String userId;
    private String model;
    private String registrationNo;

    private SharedPreferences sharedPreferences;


    public UserSession(Context context) {
        this.context = context;
        sharedPreferences = context.getSharedPreferences("userInfo", Context.MODE_PRIVATE);
    }


    // Log Out function
    public void removeUser() {
        sharedPreferences.edit().clear().commit();
    }


    public String getModel() {
        model = sharedPreferences.getString("model", "");
        return model;
    }

    public void setModel(String model) {
        this.model = model;
        sharedPreferences.edit().putString("model", model).commit();
    }

    public String getRegistrationNo() {
        registrationNo = sharedPreferences.getString("registrationNo", "");
        return registrationNo;
    }

    public void setRegistrationNo(String registrationNo) {
        this.registrationNo = registrationNo;
        sharedPreferences.edit().putString("registrationNo", registrationNo).commit();

    }


    public String getUserId() {
        userId = sharedPreferences.getString("userId", "");
        return userId;
    }

    public void setUserId(String userId) {

        this.userId = userId;
        sharedPreferences.edit().putString("userId", userId).commit();

    }

    public String getName() {
        name = sharedPreferences.getString("name", "");
        return name;
    }

    public void setName(String name) {
        this.name = name;
        sharedPreferences.edit().putString("name", name).commit();

    }


    // Getter Setter

    public String getEmail() {
        email = sharedPreferences.getString("email", "");
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        sharedPreferences.edit().putString("email", email).commit();
    }

    public String getPassword() {
        email = sharedPreferences.getString("password", "");
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
        sharedPreferences.edit().putString("password", password).commit();
    }

}