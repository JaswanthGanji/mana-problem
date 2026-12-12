
package com.manaproblem.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manaproblem.backend.bo.GrievanceSlaRuleBO;
import com.manaproblem.backend.repository.GrievanceSlaRuleRepository;
import com.manaproblem.backend.vo.GrievanceSlaRuleVO;

@Service
@Transactional
public class GrievanceSlaRuleService {

    private final GrievanceSlaRuleRepository repository;

    public GrievanceSlaRuleService(
            GrievanceSlaRuleRepository repository) {
        this.repository = repository;
    }

    public GrievanceSlaRuleVO createRule(GrievanceSlaRuleVO vo) {

        validate(vo);

        String category = vo.getCategory().trim();
        String priority = vo.getPriority().trim().toUpperCase();

        if (repository.existsByCategoryIgnoreCaseAndPriorityIgnoreCase(
                category, priority)) {
            throw new RuntimeException("SLA rule already exists");
        }

        GrievanceSlaRuleBO rule = new GrievanceSlaRuleBO();

        rule.setCategory(category);
        rule.setPriority(priority);
        rule.setTargetHours(vo.getTargetHours());
        rule.setActive(true);

        return convertToVO(repository.save(rule));
    }

    public GrievanceSlaRuleVO updateRule(
            Long id, GrievanceSlaRuleVO vo) {

        validate(vo);

        GrievanceSlaRuleBO rule = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("SLA rule not found"));

        String category = vo.getCategory().trim();
        String priority = vo.getPriority().trim().toUpperCase();

        if (repository.existsByCategoryIgnoreCaseAndPriorityIgnoreCaseAndIdNot(
                category, priority, id)) {
            throw new RuntimeException("SLA rule already exists");
        }

        rule.setCategory(category);
        rule.setPriority(priority);
        rule.setTargetHours(vo.getTargetHours());

        if (vo.getActive() != null) {
            rule.setActive(vo.getActive());
        }

        return convertToVO(repository.save(rule));
    }

    @Transactional(readOnly = true)
    public List<GrievanceSlaRuleVO> getAllRules() {

        return repository.findAll()
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GrievanceSlaRuleVO> getActiveRules() {

        return repository.findByActiveTrueOrderByCategoryAscPriorityAsc()
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    public void deactivateRule(Long id) {

        GrievanceSlaRuleBO rule = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("SLA rule not found"));

        rule.setActive(false);
        repository.save(rule);
    }

    private void validate(GrievanceSlaRuleVO vo) {

        if (vo.getCategory() == null || vo.getCategory().isBlank()) {
            throw new RuntimeException("Category is required");
        }

        if (vo.getPriority() == null || vo.getPriority().isBlank()) {
            throw new RuntimeException("Priority is required");
        }

        if (vo.getTargetHours() == null || vo.getTargetHours() <= 0) {
            throw new RuntimeException(
                    "Target hours must be greater than zero");
        }
    }

    private GrievanceSlaRuleVO convertToVO(
            GrievanceSlaRuleBO rule) {

        GrievanceSlaRuleVO vo = new GrievanceSlaRuleVO();

        vo.setId(rule.getId());
        vo.setCategory(rule.getCategory());
        vo.setPriority(rule.getPriority());
        vo.setTargetHours(rule.getTargetHours());
        vo.setActive(rule.getActive());
        vo.setCreatedAt(rule.getCreatedAt());
        vo.setUpdatedAt(rule.getUpdatedAt());

        return vo;
    }
}
