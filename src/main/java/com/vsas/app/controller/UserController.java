package com.vsas.app.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class UserController {

  @GetMapping("/user/dashboard")
  public String userDashboard() { return "loggeddashboard"; }

  @GetMapping("/user/scrolls")
  public String userViewAll() { return "loggedviewallscrolls"; }

  @GetMapping("/user/myscrolls")
  public String userMyScrolls() { return "loggedviewmyscrolls"; }

  @GetMapping("/user/upload")
  public String userUpload() { return "loggeduploadscrolls"; }
}
