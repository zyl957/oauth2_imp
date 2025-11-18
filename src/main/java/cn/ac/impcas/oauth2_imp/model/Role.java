package cn.ac.impcas.oauth2_imp.model;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "role")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "name", unique = true, nullable = false)
    private String name; // 角色名，如：ROLE_USER, ROLE_ADMIN
    
    @Column(name = "description")
    private String description;
    
    @Builder.Default
    @ManyToMany(mappedBy = "roles")
    private Set<UserAccount> users = new HashSet<>();
    
    @Builder.Default 
    @ManyToMany(fetch = FetchType.LAZY)  // 改为 LAZY
    @JoinTable(
        name = "role_authorities",
        joinColumns = @JoinColumn(name = "role_id"),
        inverseJoinColumns = @JoinColumn(name = "authority_id")
    )
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<Authority> authorities = new HashSet<>();
}
