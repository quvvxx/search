package com.example.search.domain.school.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "schools", indexes = @Index(name = "idx_kind_name", columnList = ("kind, name")))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class School {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_code", length = 20)
    private String schoolCode;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100)
    private String chosung;

    @Column(length = 30)
    private String kind;

    @Column(length = 255)
    private String address;

    @Builder
    public School(String schoolCode, String name, String chosung, String kind, String address){
        this.schoolCode = schoolCode;
        this.name = name;
        this.chosung = chosung;
        this.kind = kind;
        this.address = address;
    }
}
