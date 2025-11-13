package cn.ac.impcas.oauth2_imp.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "authority")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Authority {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "name", unique = true, nullable = false)
    private String name; // 权限名，如：USER_READ, USER_WRITE
    
    @Column(name = "description")
    private String description;
}
