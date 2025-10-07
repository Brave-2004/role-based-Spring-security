package G50.pdp.entity;

import G50.pdp.enums.PermissionEnum;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@Entity(name = "roles")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @CollectionTable(
            name = "role_permission",
            joinColumns = @JoinColumn(name = "role_id")
    )
    @ToString.Exclude
    @Enumerated(EnumType.STRING)
    @ElementCollection
    @Column(name = "permission")
    private List<PermissionEnum> permissions;
}
