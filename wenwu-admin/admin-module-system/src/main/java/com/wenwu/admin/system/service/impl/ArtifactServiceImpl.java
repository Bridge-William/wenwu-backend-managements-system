package com.wenwu.admin.system.service.impl;

import com.wenwu.admin.common.context.CurrentUserHolder;
import com.wenwu.admin.common.exception.BizException;
import com.wenwu.admin.common.exception.ConcurrentUpdateException;
import com.wenwu.admin.common.exception.NotFoundException;
import com.wenwu.admin.common.model.dto.PageResult;
import com.wenwu.admin.system.converter.ArtifactConverter;
import com.wenwu.admin.system.model.dto.ArtifactCreateRequest;
import com.wenwu.admin.system.model.dto.ArtifactQueryRequest;
import com.wenwu.admin.system.model.dto.ArtifactUpdateRequest;
import com.wenwu.admin.system.model.entity.ArtifactEntity;
import com.wenwu.admin.system.model.entity.ArtifactImageEntity;
import com.wenwu.admin.system.model.vo.ArtifactDetailVO;
import com.wenwu.admin.system.model.vo.ArtifactListItemVO;
import com.wenwu.admin.system.repository.ArtifactImageRepository;
import com.wenwu.admin.system.repository.ArtifactRepository;
import com.wenwu.admin.system.repository.DynastyRepository;
import com.wenwu.admin.system.repository.MuseumRepository;
import com.wenwu.admin.system.service.ArtifactService;
import com.wenwu.admin.system.service.FileStorageService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
@RequiredArgsConstructor
public class ArtifactServiceImpl implements ArtifactService {

    private final ArtifactRepository artifactRepository;
    private final ArtifactImageRepository imageRepository;
    private final MuseumRepository museumRepository;
    private final DynastyRepository dynastyRepository;
    private final ArtifactConverter converter;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional(readOnly = true)
    public PageResult<ArtifactListItemVO> list(ArtifactQueryRequest request) {
        Specification<ArtifactEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("deleted"), 0));

            if (StringUtils.hasText(request.getCategory())) {
                predicates.add(cb.equal(root.get("category"), request.getCategory()));
            }
            if (request.getDynastyId() != null) {
                predicates.add(cb.equal(root.get("dynastyId"), request.getDynastyId()));
            }
            if (request.getMuseumId() != null) {
                predicates.add(cb.equal(root.get("museumId"), request.getMuseumId()));
            }
            if (StringUtils.hasText(request.getStatus())) {
                predicates.add(cb.equal(root.get("status"), request.getStatus()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Pageable pageable = PageRequest.of(
                request.getPage() - 1,
                request.getSize(),
                Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<ArtifactEntity> page;
        if (StringUtils.hasText(request.getKeyword())) {
            // 有关键词时走 FULLTEXT 索引
            page = artifactRepository.fullTextSearch(
                    request.getKeyword() + "*", pageable);
        } else {
            page = artifactRepository.findAll(spec, pageable);
        }

        List<ArtifactListItemVO> list = page.getContent().stream()
                .map(e -> {
                    String museumName = e.getMuseumId() != null
                            ? museumRepository.findById(e.getMuseumId())
                                    .map(m -> m.getName()).orElse(null)
                            : null;
                    String dynastyName = e.getDynastyId() != null
                            ? dynastyRepository.findById(e.getDynastyId())
                                    .map(d -> d.getName()).orElse(null)
                            : null;
                    return converter.toListItemVO(e, museumName, dynastyName);
                })
                .collect(Collectors.toList());

        return PageResult.<ArtifactListItemVO>builder()
                .total(page.getTotalElements())
                .page(request.getPage())
                .size(request.getSize())
                .records(list)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ArtifactDetailVO detail(Long id) {
        ArtifactEntity entity = artifactRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("文物不存在"));

        ArtifactDetailVO vo = converter.toDetailVO(entity);

        // 博物馆/朝代名称
        if (entity.getMuseumId() != null) {
            museumRepository.findById(entity.getMuseumId())
                    .ifPresent(m -> vo.setMuseumName(m.getName()));
        }
        if (entity.getDynastyId() != null) {
            dynastyRepository.findById(entity.getDynastyId())
                    .ifPresent(d -> vo.setDynastyName(d.getName()));
        }

        // 图片列表
        List<ArtifactImageEntity> images =
                imageRepository.findByArtifactIdOrderBySortOrder(id);
        vo.setImageUrls(images.stream()
                .map(img -> "/api/admin/files/" + img.getId())
                .collect(Collectors.toList()));

        // 创建人/审核人（简化版）
        if (entity.getCreatedBy() != null) {
            vo.setCreatedByName("用户" + entity.getCreatedBy());
        }
        if (entity.getReviewedBy() != null) {
            vo.setReviewedByName("用户" + entity.getReviewedBy());
        }

        return vo;
    }

    @Override
    @Transactional
    public Long create(ArtifactCreateRequest request) {
        // 名称唯一性校验
        artifactRepository.findByNameAndDeleted(request.getName(), 0)
                .ifPresent(a -> { throw new BizException("文物名称已存在"); });

        // DTO → 实体
        ArtifactEntity entity = converter.fromCreateRequest(request);
        entity.setStatus("draft");
        entity.setCreatedBy(CurrentUserHolder.getUserId());
        entity.setVersion(1);

        // 保存获取ID
        artifactRepository.save(entity);

        // 生成文物编号: ART-{8位ID}
        entity.setArtifactCode(String.format("ART-%08d", entity.getId()));

        // 保存图片（如有）
        if (request.getImages() != null && !request.getImages().isEmpty()) {
            int order = 0;
            for (var file : request.getImages()) {
                if (file.isEmpty()) continue;
                var meta = fileStorageService.store(file, "artifacts");
                var img = new ArtifactImageEntity();
                img.setArtifactId(entity.getId());
                img.setFileName(file.getOriginalFilename());
                img.setFilePath(meta.getFilePath());
                img.setFileSize(meta.getFileSize());
                img.setIsPrimary(order == 0 ? 1 : 0);
                img.setSortOrder(order++);
                imageRepository.save(img);
            }
        }

        artifactRepository.save(entity);

        log.info("新增文物: id={}, code={}, name={}, by={}",
                entity.getId(), entity.getArtifactCode(), entity.getName(),
                CurrentUserHolder.getUsername());
        return entity.getId();
    }

    @Override
    @Transactional
    public void update(Long id, ArtifactUpdateRequest request) {
        ArtifactEntity entity = artifactRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("文物不存在"));

        // 乐观锁校验
        if (!entity.getVersion().equals(request.getVersion())) {
            throw new ConcurrentUpdateException(
                    "数据已被其他管理员修改，请刷新后重试");
        }

        // 状态流转：已发布 → 编辑 → 回退到待审核
        if ("published".equals(entity.getStatus())) {
            entity.setStatus("pending");
        }

        // 更新字段
        converter.updateEntity(request, entity);
        entity.setVersion(entity.getVersion() + 1);

        artifactRepository.save(entity);
        log.info("编辑文物: id={}, name={}, by={}", id, entity.getName(),
                CurrentUserHolder.getUsername());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ArtifactEntity entity = artifactRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("文物不存在"));

        entity.setDeleted(1);
        artifactRepository.save(entity);
        log.info("删除文物: id={}, name={}, by={}", id, entity.getName(),
                CurrentUserHolder.getUsername());
    }
}
