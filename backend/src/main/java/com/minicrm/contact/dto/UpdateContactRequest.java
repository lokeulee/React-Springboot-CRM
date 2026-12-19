package com.minicrm.contact.dto;

public class UpdateContactRequest {
    
    private String name;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String state;
    private String zip;
    private String country; 

    public UpdateContactRequest(String name, 
        String email, 
        String phone, 
        String address, 
        String city, 
        String state, 
        String zip, 
        String country) {
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.address = address;
            this.city = city;
            this.state = state;
            this.zip = zip;
            this.country = country;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }
    
    public String getZip() {
        return zip;
    }

    public String getCountry() {
        return country;
    }

}
