
package com.app.file.dedup.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.app.file.dedup.model.FileRecord;

import java.util.Optional;

public interface FileRepository extends JpaRepository<FileRecord, Long> {
    Optional<FileRecord> findFirstByHash(String hash);
}
