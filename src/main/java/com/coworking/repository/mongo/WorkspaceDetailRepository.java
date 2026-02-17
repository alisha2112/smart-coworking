package com.coworking.repository.mongo;

import com.coworking.model.document.WorkspaceDetail;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WorkspaceDetailRepository extends MongoRepository<WorkspaceDetail, String> {
    Optional<WorkspaceDetail> findByWorkspaceId(Long workspaceId);
    void deleteByWorkspaceId(Long workspaceId);
}
