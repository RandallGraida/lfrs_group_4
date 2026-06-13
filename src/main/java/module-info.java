module org.example.lfrs_group_4_oop {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.bootstrapfx.core;
    requires java.sql;
    requires java.prefs;
    
    // Spring Boot requirements
    requires spring.boot;
    requires spring.boot.autoconfigure;
    requires spring.context;
    requires spring.beans;
    requires spring.core;
    requires spring.jdbc;
    requires spring.tx;
    
    // HTTP Client module
    requires java.net.http;
    
    // Jackson databind module
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;
    
    // Spring web module for Rest Controllers
    requires spring.web;
    requires javafx.swing;
    requires webcam.capture;

    opens org.example.lfrs_group_4_oop to javafx.fxml, spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.controller to javafx.fxml, spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.dto to javafx.base, spring.core;
    opens org.example.lfrs_group_4_oop.service to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.model to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.dao to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.config to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.database to spring.core, spring.beans, spring.context;
    
    exports org.example.lfrs_group_4_oop;
    exports org.example.lfrs_group_4_oop.controller;
    exports org.example.lfrs_group_4_oop.dao;
    exports org.example.lfrs_group_4_oop.entity;
    exports org.example.lfrs_group_4_oop.repository;
    exports org.example.lfrs_group_4_oop.model;
    exports org.example.lfrs_group_4_oop.database;
    exports org.example.lfrs_group_4_oop.exception;
    exports org.example.lfrs_group_4_oop.validator;
    exports org.example.lfrs_group_4_oop.dto;
    exports org.example.lfrs_group_4_oop.service;
    exports org.example.lfrs_group_4_oop.config;
}
