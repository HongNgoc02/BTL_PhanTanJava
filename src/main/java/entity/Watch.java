package entity;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
@Data


@Entity
@Table(name = "watches")
public class Watch implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "watch_id")
    private int id;

    @Column(name = "watch_name", nullable = false)
    private String name;

    private double price;
    private int quantity;
    private String image_path;
    private String status;

    @ManyToOne
    @JoinColumn(name = "type_id")
    private WatchType type;


}