package com.lowlands.coffee.modules.storage.service.impl;

import com.lowlands.coffee.modules.storage.dto.StorageUploadResponse;
import com.lowlands.coffee.modules.storage.exception.StorageException;
import com.lowlands.coffee.modules.storage.service.StorageService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@ConditionalOnProperty(name = "storage.provider", havingValue = "disabled", matchIfMissing = true)
public class DisabledStorageService implements StorageService {

    @Override
    public StorageUploadResponse upload(MultipartFile file, String folder) {
        throw new StorageException("Image upload storage is not configured. Set STORAGE_PROVIDER=minio and MinIO variables.");
    }
}
