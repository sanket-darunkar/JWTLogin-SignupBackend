package com.basicauth.jwtauth.Controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/student")
public class StudentController {

    @RequestMapping("/dashboard")
    public String studnetDashboard(){
        return "Student DashBoard";
    }
}
