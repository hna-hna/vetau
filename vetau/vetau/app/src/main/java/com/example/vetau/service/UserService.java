package com.example.vetau.service;


import com.example.vetau.model.Users;

import java.util.List;

public interface UserService {

    public void addUsers(Users user);

    public List<Users> getUsersById(String id);



}