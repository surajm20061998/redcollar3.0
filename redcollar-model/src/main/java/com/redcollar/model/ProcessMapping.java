package com.redcollar.model;

import java.util.List;
import java.util.ArrayList;
import javax.persistence.*;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// entity could used for both jbpm and external uses;
// This data is used by two parts of the system
// How does the change in User db affect JBPM's db, making sure they're interacting
// TODO: marshalling strategy
// JPA marshaller and persistence unit configured in the kie-deployment-descriptor.xml file from 12.6 JBPM Doc
// @javax.persistence.Entity  
// @javax.persistence.Table(name = "Person")  
// public class User extends org.drools.persistence.jpa.marshaller.VariableEntity  
// implements java.io.Serializable {
@Entity
@Table(name = "process_mapping")
public class ProcessMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "manuf_process_id", nullable = false, unique = true)
    private Long manufProcessId;

    @Column(name = "twin_process_id", nullable = false)
    private Long twinProcessId;

    public ProcessMapping() {}

    public ProcessMapping(Long manufProcessId, Long twinProcessId) {
        this.manufProcessId = manufProcessId;
        this.twinProcessId = twinProcessId;
    }

    public Long getId() {
        return id;
    }

    public Long getManufProcessId() {
        return manufProcessId;
    }

    public void setManufProcessId(Long manufProcessId) {
        this.manufProcessId = manufProcessId;
    }

    public Long getTwinProcessId() {
        return twinProcessId;
    }

    public void setTwinProcessId(Long twinProcessId) {
        this.twinProcessId = twinProcessId;
    }

    @Override
    public String toString() {
        return "ProcessMapping{" +
                "id=" + id +
                ", manufProcessId=" + manufProcessId +
                ", twinProcessId=" + twinProcessId +
                '}';
    }
}