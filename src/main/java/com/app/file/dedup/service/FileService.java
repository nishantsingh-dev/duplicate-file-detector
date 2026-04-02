
package com.app.file.dedup.service;

import com.app.file.dedup.model.FileRecord;
import com.app.file.dedup.repo.FileRepository;
import com.app.file.dedup.util.HashUtil;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.util.Optional;

@Service
public class FileService {

    private final FileRepository repo;
    private final StorageService storage;
    private final StringRedisTemplate redis;

    private static final String PREFIX = "filehash:";

    public FileService(FileRepository repo, StorageService storage, StringRedisTemplate redis) {
        this.repo = repo;
        this.storage = storage;
        this.redis = redis;
    }

    public String upload(MultipartFile file) {
        try {
            // 1) compute hash (streaming)
            String hash = HashUtil.sha256(file.getInputStream());
            String key = PREFIX + hash;

            // 2) check Redis cache
            String cached = redis.opsForValue().get(key);
            if (cached != null) {
                return "Duplicate (cache): existingId=" + cached;
            }

            // 3) check DB
            Optional<FileRecord> existing = repo.findFirstByHash(hash);
            if (existing.isPresent()) {
                // warm cache
                redis.opsForValue().set(key, String.valueOf(existing.get().getId()), Duration.ofHours(6));
                return "Duplicate (db): existingId=" + existing.get().getId();
            }

            // 4) store file
            String path = storage.save(file);

            // 5) persist metadata
            FileRecord rec = new FileRecord();
            rec.setFileName(file.getOriginalFilename());
            rec.setHash(hash);
            rec.setSize(file.getSize());
            rec.setStoragePath(path);

            FileRecord saved = repo.save(rec);

            // 6) update cache
            redis.opsForValue().set(key, String.valueOf(saved.getId()), Duration.ofHours(6));

            return "Stored id=" + saved.getId();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
