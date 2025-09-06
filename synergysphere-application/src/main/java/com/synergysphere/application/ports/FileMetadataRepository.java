package com.synergysphere.application.ports;

import com.synergysphere.domain.filemanagement.FileMetadata;
import com.synergysphere.domain.filemanagement.valueobjects.FileType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository port for FileMetadata aggregate
 */
public interface FileMetadataRepository {
    FileMetadata save(FileMetadata fileMetadata);
    Optional<FileMetadata> findById(UUID id);
    List<FileMetadata> findByTeamId(UUID teamId);
    List<FileMetadata> findByProjectId(UUID projectId);
    List<FileMetadata> findByUploadedById(UUID uploadedById);
    List<FileMetadata> findByFileType(FileType fileType);
    List<FileMetadata> findByTeamIdAndFileType(UUID teamId, FileType fileType);
    void delete(FileMetadata fileMetadata);
}
