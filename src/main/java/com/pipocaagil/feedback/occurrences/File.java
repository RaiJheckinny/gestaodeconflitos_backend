package com.pipocaagil.feedback.occurrences;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "occurrence_files")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class File {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String urlName;

    @Column(nullable = false, length = 1000)
    private String urlFile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "occurrence_id", nullable = false)
    private Occurrence occurrence;
}