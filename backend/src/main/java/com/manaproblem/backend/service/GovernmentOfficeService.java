
package com.manaproblem.backend.service;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manaproblem.backend.bo.*;
import com.manaproblem.backend.repository.*;
import com.manaproblem.backend.vo.GovernmentOfficeVO;

@Service
public class GovernmentOfficeService {

    private final GovernmentOfficeRepository officeRepository;
    private final StateRepository stateRepository;
    private final DistrictRepository districtRepository;
    private final MandalRepository mandalRepository;
    private final LocalBodyRepository localBodyRepository;

    public GovernmentOfficeService(
            GovernmentOfficeRepository officeRepository,
            StateRepository stateRepository,
            DistrictRepository districtRepository,
            MandalRepository mandalRepository,
            LocalBodyRepository localBodyRepository) {

        this.officeRepository = officeRepository;
        this.stateRepository = stateRepository;
        this.districtRepository = districtRepository;
        this.mandalRepository = mandalRepository;
        this.localBodyRepository = localBodyRepository;
    }

    @Transactional
    public GovernmentOfficeVO createOffice(GovernmentOfficeVO vo) {

        if (vo.getOfficeCode() == null || vo.getOfficeCode().isBlank()
                || vo.getOfficeName() == null || vo.getOfficeName().isBlank()
                || vo.getOfficeLevel() == null || vo.getOfficeLevel().isBlank()
                || vo.getStateId() == null) {
            throw new RuntimeException("Required office details are missing");
        }

        String code = vo.getOfficeCode().trim().toUpperCase(Locale.ROOT);
        String level = vo.getOfficeLevel().trim().toUpperCase(Locale.ROOT);

        if (officeRepository.existsByOfficeCode(code)) {
            throw new RuntimeException("Office code already exists");
        }

        if (!List.of("STATE", "DISTRICT", "MANDAL", "LOCAL_BODY")
                .contains(level)) {
            throw new RuntimeException("Invalid office level");
        }

        GovernmentOfficeBO office = new GovernmentOfficeBO();

        office.setOfficeCode(code);
        office.setOfficeName(vo.getOfficeName().trim());
        office.setOfficeLevel(level);
        office.setState(stateRepository.findById(vo.getStateId())
                .orElseThrow(() -> new RuntimeException("State not found")));

        if (vo.getDistrictId() != null) {
            DistrictBO district = districtRepository.findById(vo.getDistrictId())
                    .orElseThrow(() -> new RuntimeException("District not found"));

            if (!district.getState().getId().equals(vo.getStateId())) {
                throw new RuntimeException("District does not belong to selected state");
            }
            office.setDistrict(district);
        }

        if (vo.getMandalId() != null) {
            MandalBO mandal = mandalRepository.findById(vo.getMandalId())
                    .orElseThrow(() -> new RuntimeException("Mandal not found"));

            if (office.getDistrict() == null
                    || !mandal.getDistrict().getId().equals(office.getDistrict().getId())) {
                throw new RuntimeException("Mandal does not belong to selected district");
            }
            office.setMandal(mandal);
        }

        if (vo.getLocalBodyId() != null) {
            LocalBodyBO localBody = localBodyRepository.findById(vo.getLocalBodyId())
                    .orElseThrow(() -> new RuntimeException("Local body not found"));

            if (office.getDistrict() == null
                    || !localBody.getDistrict().getId().equals(office.getDistrict().getId())) {
                throw new RuntimeException("Local body does not belong to selected district");
            }
            office.setLocalBody(localBody);
        }

        if ("DISTRICT".equals(level) && office.getDistrict() == null) {
            throw new RuntimeException("District is required for district office");
        }

        if ("MANDAL".equals(level) && office.getMandal() == null) {
            throw new RuntimeException("Mandal is required for mandal office");
        }

        if ("LOCAL_BODY".equals(level) && office.getLocalBody() == null) {
            throw new RuntimeException("Local body is required for local body office");
        }

        if (vo.getParentOfficeId() != null) {
            GovernmentOfficeBO parent = officeRepository.findById(vo.getParentOfficeId())
                    .orElseThrow(() -> new RuntimeException("Parent office not found"));

            if (parent.getId().equals(office.getId())) {
                throw new RuntimeException("Office cannot be its own parent");
            }
            office.setParentOffice(parent);
        }

        office.setOfficeAddress(vo.getOfficeAddress());
        office.setContactNumber(vo.getContactNumber());
        office.setOfficialEmail(vo.getOfficialEmail());
        office.setOfficeStatus("ACTIVE");

        return convertToVO(officeRepository.save(office));
    }

    public List<GovernmentOfficeVO> getAllOffices() {
        return officeRepository.findAll().stream()
                .map(this::convertToVO).collect(Collectors.toList());
    }

    public GovernmentOfficeVO getOfficeById(Long id) {
        return officeRepository.findById(id)
                .map(this::convertToVO)
                .orElseThrow(() -> new RuntimeException("Office not found"));
    }

    public List<GovernmentOfficeVO> getByDistrict(Long districtId) {
        return officeRepository.findByDistrict_Id(districtId).stream()
                .map(this::convertToVO).collect(Collectors.toList());
    }

    public List<GovernmentOfficeVO> getByLevel(String level) {
        return officeRepository.findByOfficeLevelIgnoreCase(level).stream()
                .map(this::convertToVO).collect(Collectors.toList());
    }

    @Transactional
    public GovernmentOfficeVO updateStatus(Long id, String status) {
        String normalized = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);

        if (!List.of("ACTIVE", "INACTIVE").contains(normalized)) {
            throw new RuntimeException("Invalid office status");
        }

        GovernmentOfficeBO office = officeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Office not found"));

        office.setOfficeStatus(normalized);
        return convertToVO(officeRepository.save(office));
    }

    private GovernmentOfficeVO convertToVO(GovernmentOfficeBO office) {
        GovernmentOfficeVO vo = new GovernmentOfficeVO();

        vo.setId(office.getId());
        vo.setOfficeCode(office.getOfficeCode());
        vo.setOfficeName(office.getOfficeName());
        vo.setOfficeLevel(office.getOfficeLevel());
        vo.setParentOfficeId(office.getParentOffice() == null ? null : office.getParentOffice().getId());
        vo.setStateId(office.getState().getId());
        vo.setDistrictId(office.getDistrict() == null ? null : office.getDistrict().getId());
        vo.setMandalId(office.getMandal() == null ? null : office.getMandal().getId());
        vo.setLocalBodyId(office.getLocalBody() == null ? null : office.getLocalBody().getId());
        vo.setOfficeAddress(office.getOfficeAddress());
        vo.setContactNumber(office.getContactNumber());
        vo.setOfficialEmail(office.getOfficialEmail());
        vo.setOfficeStatus(office.getOfficeStatus());
        vo.setCreatedAt(office.getCreatedAt());

        return vo;
    }
}
