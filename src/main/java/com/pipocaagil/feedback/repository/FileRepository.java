package com.pipocaagil.feedback.repository;

import com.pipocaagil.feedback.occurrences.File;
import com.pipocaagil.feedback.occurrences.Occurrence;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

public interface FileRepository extends JpaRepository<File, Long> {

    @Modifying
    @Transactional
    void deleteByOccurrence(Occurrence occurrence);
}
