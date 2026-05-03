package entity;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder @ToString
@Data


@Entity
@Table(name = "watch_types")
public class WatchType implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "type_id")
    private int id;

    @Column(name = "type_name", nullable = false)
    private String typeName;

    private String description;

    @OneToMany(mappedBy = "type", fetch = FetchType.EAGER)
    private List<Watch> watches;

}