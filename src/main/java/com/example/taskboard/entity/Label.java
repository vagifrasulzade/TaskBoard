package com.example.taskboard.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Getter @Setter
@Entity
@Table(name="labels")
@SQLDelete(sql = "UPDATE labels SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
@NoArgsConstructor @AllArgsConstructor @Builder
public class Label {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false,length = 100)
    private String name;
    @Column(nullable = false,length = 10)
    private String color;
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "owner_id")
    private User owner;
    @Column(nullable = false)
    private boolean deleted;
}
