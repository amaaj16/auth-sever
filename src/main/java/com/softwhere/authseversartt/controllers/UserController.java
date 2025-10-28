package com.softwhere.authseversartt.controllers;

import com.softwhere.authseversartt.dtos.UserDto;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/secure/users")
public class UserController {

    @PostMapping
    public void createUser(){

    }
    @PutMapping("/${user}")
    public void updateUser(@PathVariable String user){

    }
    @DeleteMapping("/${user}")
    public void deleteUser(){

    }
    @PostMapping("/migrate")
    public void migrateUsers(@RequestBody List<UserDto> users){

    }

    @PutMapping("/${user}/password/${option}")
    public void managementPassword(@PathVariable String user, @PathVariable String option){}
}
