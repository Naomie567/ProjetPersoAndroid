package com.example.projetperso.model;

import java.util.ArrayList;
import java.util.List;

public class HydraCollection<T>{
private List<T> member = new ArrayList<>();
private int totalItems;
    public List<T> getMember() {
        return member;

}
public int getTotalItems() {
    return totalItems;
}
}