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
@Getter
@Setter
@Table(name = "users",
	uniqueConstraints = {
		@UniqueConstraint(columnNames = "name"),
		@UniqueConstraint(columnNames = "email")
	})
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank
	@Size(max = 50)
	private String name;

	@NotBlank
	@Size(max = 254)
	@Email
	private String email;

	@NotBlank
	private String address;

	@OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Order> orders = new ArrayList<>();

	public User() {}

	public User(String name, String email, String address) {
		this.name = name;
		this.email = email;
		this.address = address;
	}

	public List<Order> getOrders() {
		return orders;
	}

	public void setOrders(List<Order> orders) {
		this.orders = orders;
	}
}