package com.example.demo.airplanes.entity;

import jakarta.persistence.*;
import lombok.*;

@Table(name = "airplanes")
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AirplaneEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tail_number", nullable = false, unique = true)
    private String tailNumber;

    @Column(name = "model", nullable = false)
    private String model;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "airline", nullable = false)
    private String airline;
}
