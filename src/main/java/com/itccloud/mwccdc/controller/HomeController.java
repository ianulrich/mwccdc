package com.itccloud.mwccdc.controller;

import com.itccloud.mwccdc.service.PersonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    
    @Autowired
    private PersonService personService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("persons", personService.getAllPersons());
        model.addAttribute("pageTitle", "Persons List");
        return "index-form";
    }
}