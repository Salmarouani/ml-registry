package ma.inpt.mlregistry.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Embeddable
public class Location {
    @Column(length = 100)
    private String street;

    @Column(length = 30)
    private String city;

    @Column(length = 30)
    private String state;

    @Column(length = 30)
    private String country;

    @Column(length = 10)
    private String timezone;

    public Location() {}



    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }
}
