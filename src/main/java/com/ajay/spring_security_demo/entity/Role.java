package com.ajay.spring_security_demo.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.*;
import java.util.HashSet;
import java.util.Set;

@Builder
@Entity
@Table(name = "roles")
@ToString(exclude = "users")
@EqualsAndHashCode(exclude = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Role {
    @Id
    private Long id;
    private String name;
    private String description;
    private String authority;
    private Boolean active;
    @JsonIgnore
    @ManyToMany(mappedBy = "roles")
    private Set<User> users=new HashSet<>();
}
