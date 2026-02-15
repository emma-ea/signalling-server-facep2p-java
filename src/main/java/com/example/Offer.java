package com.example;

import java.util.List;

public class Offer {
    
    private String offererUsername;
    private Object offer;
    private List<Object> offererIceCandidates;
    private String answererUsername;
    private Object answer;
    private String answererIceCandidates;

    public String getOffererUsername() {
        return offererUsername;
    }
    public void setOffererUsername(String offererUsername) {
        this.offererUsername = offererUsername;
    }
    public Object getOffer() {
        return offer;
    }
    public void setOffer(Object offer) {
        this.offer = offer;
    }
    public List<Object> getOffererIceCandidates() {
        return offererIceCandidates;
    }
    public void setOffererIceCandidates(List<Object> offererIceCandidates) {
        this.offererIceCandidates = offererIceCandidates;
    }
    public String getAnswererUsername() {
        return answererUsername;
    }
    public void setAnswererUsername(String answererUsername) {
        this.answererUsername = answererUsername;
    }
    public Object getAnswerer() {
        return answer;
    }
    public void setAnswerer(Object answererOffer) {
        this.answer = answererOffer;
    }
    public String getAnswererIceCandidates() {
        return answererIceCandidates;
    }
    public void setAnswererIceCandidates(String answererIceCandidates) {
        this.answererIceCandidates = answererIceCandidates;
    }

    

}
