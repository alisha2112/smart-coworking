package com.coworking.model.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Document(collection = "workspace_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkspaceDetail {
    @Id
    private String id;

    @Indexed(unique = true)
    private Long workspaceId;

    private String description;
    private String imageUrl;
    private Map<String, Object> amenities;

    @Builder.Default
    private List<Review> reviews = new ArrayList<>();
}
