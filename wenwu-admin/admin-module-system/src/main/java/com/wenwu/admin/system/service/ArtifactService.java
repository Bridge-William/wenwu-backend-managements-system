package com.wenwu.admin.system.service;

import com.wenwu.admin.common.model.dto.PageResult;
import com.wenwu.admin.system.model.dto.ArtifactCreateRequest;
import com.wenwu.admin.system.model.dto.ArtifactQueryRequest;
import com.wenwu.admin.system.model.dto.ArtifactUpdateRequest;
import com.wenwu.admin.system.model.entity.ArtifactEntity;
import com.wenwu.admin.system.model.vo.ArtifactDetailVO;
import com.wenwu.admin.system.model.vo.ArtifactListItemVO;

import java.util.Map;

public interface ArtifactService {

    PageResult<ArtifactListItemVO> list(ArtifactQueryRequest request);

    ArtifactDetailVO detail(Long id);

    Long create(ArtifactCreateRequest request);

    void update(Long id, ArtifactUpdateRequest request);

    void delete(Long id);
}
