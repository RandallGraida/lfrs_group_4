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
    requires spring.boot.persistence;
    requires spring.boot.test;
    requires spring.boot.webmvc.test;
    requires org.mockito;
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
    requires spring.webmvc;
    requires javafx.swing;
    requires webcam.capture;
    requires jakarta.persistence;
    requires spring.data.jpa;

    opens org.example.lfrs_group_4_oop.shared to javafx.fxml, spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.shared.ui to javafx.fxml, spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.identity.ui to javafx.fxml, spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.identity.api.controller to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.identity.api.model to spring.core, spring.beans, spring.context, org.mockito;
    opens org.example.lfrs_group_4_oop.feature.items.ui to javafx.fxml, spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.items.api.controller to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.items.api.model to spring.core, spring.beans, spring.context, org.mockito;
    opens org.example.lfrs_group_4_oop.feature.items.api.service to spring.core, spring.beans, spring.context, org.mockito;
    opens org.example.lfrs_group_4_oop.feature.claims.ui to javafx.fxml, spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.claims.api.controller to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.claims.api.model to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.reporting.ui to javafx.fxml, spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.reporting.api.controller to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.reporting.api.service to spring.core, spring.beans, spring.context, org.mockito;
    opens org.example.lfrs_group_4_oop.feature.ai.ui to javafx.fxml, spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.ai.api.controller to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.ai.api.service to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.ai.api.dto to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.claims.api.dto to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.reporting.api.dto to javafx.base, spring.core;
    opens org.example.lfrs_group_4_oop.feature.items.api.dto to javafx.base, spring.core;
    opens org.example.lfrs_group_4_oop.feature.identity.api.domain;
    opens org.example.lfrs_group_4_oop.feature.items.api.domain;
    opens org.example.lfrs_group_4_oop.feature.claims.api.domain;
    opens org.example.lfrs_group_4_oop.feature.identity.api.persistence to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.items.api.persistence to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.claims.api.persistence to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.items.api.support to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.reporting.api.support to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.ai.api.support to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.shared.api.config to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.shared.api.persistence.database to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.feature.shared.ui.cache to spring.core, spring.beans, spring.context;
    opens org.example.lfrs_group_4_oop.shared.primitives;
    opens org.example.lfrs_group_4_oop.shared.persistence.support to spring.core, spring.beans, spring.context;
    
    exports org.example.lfrs_group_4_oop.shared;
    exports org.example.lfrs_group_4_oop.feature.shared.ui;
    exports org.example.lfrs_group_4_oop.feature.identity.ui;
    exports org.example.lfrs_group_4_oop.feature.identity.api.controller;
    exports org.example.lfrs_group_4_oop.feature.identity.api.model;
    exports org.example.lfrs_group_4_oop.feature.items.ui;
    exports org.example.lfrs_group_4_oop.feature.items.api.controller;
    exports org.example.lfrs_group_4_oop.feature.items.api.model;
    exports org.example.lfrs_group_4_oop.feature.items.api.service;
    exports org.example.lfrs_group_4_oop.feature.claims.ui;
    exports org.example.lfrs_group_4_oop.feature.claims.api.controller;
    exports org.example.lfrs_group_4_oop.feature.claims.api.model;
    exports org.example.lfrs_group_4_oop.feature.reporting.ui;
    exports org.example.lfrs_group_4_oop.feature.reporting.api.controller;
    exports org.example.lfrs_group_4_oop.feature.reporting.api.service;
    exports org.example.lfrs_group_4_oop.feature.ai.ui;
    exports org.example.lfrs_group_4_oop.feature.ai.api.controller;
    exports org.example.lfrs_group_4_oop.feature.ai.api.service;
    exports org.example.lfrs_group_4_oop.feature.shared.api.persistence.database;
    exports org.example.lfrs_group_4_oop.feature.shared.api.exception;
    exports org.example.lfrs_group_4_oop.feature.shared.api.config;
    exports org.example.lfrs_group_4_oop.feature.ai.api.dto;
    exports org.example.lfrs_group_4_oop.feature.claims.api.dto;
    exports org.example.lfrs_group_4_oop.feature.reporting.api.dto;
    exports org.example.lfrs_group_4_oop.feature.items.api.dto;
    exports org.example.lfrs_group_4_oop.feature.identity.api.domain;
    exports org.example.lfrs_group_4_oop.feature.items.api.domain;
    exports org.example.lfrs_group_4_oop.feature.claims.api.domain;
    exports org.example.lfrs_group_4_oop.feature.identity.api.persistence;
    exports org.example.lfrs_group_4_oop.feature.items.api.persistence;
    exports org.example.lfrs_group_4_oop.feature.claims.api.persistence;
    exports org.example.lfrs_group_4_oop.feature.items.api.support;
    exports org.example.lfrs_group_4_oop.feature.reporting.api.support;
    exports org.example.lfrs_group_4_oop.feature.ai.api.support;
    exports org.example.lfrs_group_4_oop.feature.identity.api.validation;
    exports org.example.lfrs_group_4_oop.feature.items.api.validation;
    exports org.example.lfrs_group_4_oop.feature.claims.api.validation;
    exports org.example.lfrs_group_4_oop.feature.shared.ui.cache;
    exports org.example.lfrs_group_4_oop.shared.primitives;
    exports org.example.lfrs_group_4_oop.shared.persistence.support;
}
