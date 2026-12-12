
package com.manaproblem.backend.service;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.manaproblem.backend.bo.*;
import com.manaproblem.backend.repository.*;
import com.manaproblem.backend.vo.*;

@Service
@Transactional
public class GeographyService {

    private final StateRepository stateRepository;
    private final DistrictRepository districtRepository;
    private final MandalRepository mandalRepository;
    private final LocalBodyRepository localBodyRepository;
    private final VillageRepository villageRepository;
    private final WardRepository wardRepository;
    private final ConstituencyRepository constituencyRepository;
    private final AssemblyConstituencyVillageRepository assemblyVillageRepository;
    private final AssemblyConstituencyWardRepository assemblyWardRepository;
    private final ParliamentaryAssemblyMappingRepository parliamentaryMappingRepository;

    public GeographyService(
            StateRepository stateRepository,
            DistrictRepository districtRepository,
            MandalRepository mandalRepository,
            LocalBodyRepository localBodyRepository,
            VillageRepository villageRepository,
            WardRepository wardRepository,
            ConstituencyRepository constituencyRepository,
            AssemblyConstituencyVillageRepository assemblyVillageRepository,
            AssemblyConstituencyWardRepository assemblyWardRepository,
            ParliamentaryAssemblyMappingRepository parliamentaryMappingRepository) {

        this.stateRepository = stateRepository;
        this.districtRepository = districtRepository;
        this.mandalRepository = mandalRepository;
        this.localBodyRepository = localBodyRepository;
        this.villageRepository = villageRepository;
        this.wardRepository = wardRepository;
        this.constituencyRepository = constituencyRepository;
        this.assemblyVillageRepository = assemblyVillageRepository;
        this.assemblyWardRepository = assemblyWardRepository;
        this.parliamentaryMappingRepository = parliamentaryMappingRepository;
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private StateBO getState(Long id) {
        return stateRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "State not found"));
    }

    private DistrictBO getDistrict(Long id) {
        return districtRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "District not found"));
    }

    private MandalBO getMandal(Long id) {
        return mandalRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Mandal not found"));
    }

    private LocalBodyBO getLocalBody(Long id) {
        return localBodyRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Local body not found"));
    }

    private VillageBO getVillage(Long id) {
        return villageRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Village not found"));
    }

    private WardBO getWard(Long id) {
        return wardRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Ward not found"));
    }

    private ConstituencyBO getConstituency(Long id) {
        return constituencyRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Constituency not found"));
    }

    // ---------------- STATES ----------------

    @Transactional(readOnly = true)
    public List<StateVO> getAllStates() {
        return stateRepository.findAll().stream().map(state -> {
            StateVO vo = new StateVO();
            vo.setId(state.getId());
            vo.setStateName(state.getStateName());
            vo.setStateCode(state.getStateCode());
            vo.setCountryName(state.getCountryName());
            vo.setActive(state.getActive());
            return vo;
        }).toList();
    }

    @Transactional(readOnly = true)
    public List<StateVO> getActiveStates() {
        return stateRepository.findByActiveTrueOrderByStateNameAsc()
                .stream().map(state -> {
                    StateVO vo = new StateVO();
                    vo.setId(state.getId());
                    vo.setStateName(state.getStateName());
                    vo.setStateCode(state.getStateCode());
                    vo.setCountryName(state.getCountryName());
                    vo.setActive(state.getActive());
                    return vo;
                }).toList();
    }

    public StateVO createState(StateVO request) {
        if (request.getStateName() == null || request.getStateName().isBlank()
                || request.getStateCode() == null || request.getStateCode().isBlank()) {
            throw badRequest("State name and state code are required");
        }

        String code = request.getStateCode().trim().toUpperCase();

        if (stateRepository.existsByStateCode(code)) {
            throw badRequest("State code already exists");
        }

        StateBO state = new StateBO();
        state.setStateName(request.getStateName().trim());
        state.setStateCode(code);
        state.setCountryName(
                request.getCountryName() == null || request.getCountryName().isBlank()
                        ? "India" : request.getCountryName().trim());
        state.setActive(true);

        StateBO saved = stateRepository.save(state);

        StateVO response = new StateVO();
        response.setId(saved.getId());
        response.setStateName(saved.getStateName());
        response.setStateCode(saved.getStateCode());
        response.setCountryName(saved.getCountryName());
        response.setActive(saved.getActive());
        return response;
    }

    // ---------------- DISTRICTS ----------------

    @Transactional(readOnly = true)
    public List<DistrictVO> getDistricts(Long stateId) {
        return districtRepository
                .findByState_IdAndActiveTrueOrderByDistrictNameAsc(stateId)
                .stream().map(this::toDistrictVO).toList();
    }

    private DistrictVO toDistrictVO(DistrictBO district) {
        DistrictVO vo = new DistrictVO();
        vo.setId(district.getId());
        vo.setDistrictName(district.getDistrictName());
        vo.setDistrictCode(district.getDistrictCode());
        vo.setStateId(district.getState().getId());
        vo.setStateName(district.getState().getStateName());
        vo.setActive(district.getActive());
        return vo;
    }

    public DistrictVO createDistrict(DistrictVO request) {
        if (request.getDistrictName() == null || request.getDistrictName().isBlank()
                || request.getStateId() == null) {
            throw badRequest("District name and state ID are required");
        }

        StateBO state = getState(request.getStateId());

        if (districtRepository.existsByDistrictNameIgnoreCaseAndState_Id(
                request.getDistrictName().trim(), state.getId())) {
            throw badRequest("District already exists in this state");
        }

        DistrictBO district = new DistrictBO();
        district.setDistrictName(request.getDistrictName().trim());
        district.setDistrictCode(request.getDistrictCode());
        district.setState(state);
        district.setActive(true);

        return toDistrictVO(districtRepository.save(district));
    }

    // ---------------- MANDALS ----------------

    @Transactional(readOnly = true)
    public List<MandalVO> getMandals(Long districtId) {
        return mandalRepository
                .findByDistrict_IdAndActiveTrueOrderByMandalNameAsc(districtId)
                .stream().map(this::toMandalVO).toList();
    }

    private MandalVO toMandalVO(MandalBO mandal) {
        MandalVO vo = new MandalVO();
        vo.setId(mandal.getId());
        vo.setMandalName(mandal.getMandalName());
        vo.setMandalCode(mandal.getMandalCode());
        vo.setDistrictId(mandal.getDistrict().getId());
        vo.setDistrictName(mandal.getDistrict().getDistrictName());
        vo.setActive(mandal.getActive());
        return vo;
    }

    public MandalVO createMandal(MandalVO request) {
        if (request.getMandalName() == null || request.getMandalName().isBlank()
                || request.getDistrictId() == null) {
            throw badRequest("Mandal name and district ID are required");
        }

        DistrictBO district = getDistrict(request.getDistrictId());

        if (mandalRepository.existsByMandalNameIgnoreCaseAndDistrict_Id(
                request.getMandalName().trim(), district.getId())) {
            throw badRequest("Mandal already exists in this district");
        }

        MandalBO mandal = new MandalBO();
        mandal.setMandalName(request.getMandalName().trim());
        mandal.setMandalCode(request.getMandalCode());
        mandal.setDistrict(district);
        mandal.setActive(true);

        return toMandalVO(mandalRepository.save(mandal));
    }

    // ---------------- LOCAL BODIES ----------------

    @Transactional(readOnly = true)
    public List<LocalBodyVO> getLocalBodies(Long districtId) {
        return localBodyRepository.findByDistrict_IdAndActiveTrue(districtId)
                .stream().map(this::toLocalBodyVO).toList();
    }

    private LocalBodyVO toLocalBodyVO(LocalBodyBO body) {
        LocalBodyVO vo = new LocalBodyVO();
        vo.setId(body.getId());
        vo.setLocalBodyName(body.getLocalBodyName());
        vo.setLocalBodyCode(body.getLocalBodyCode());
        vo.setLocalBodyType(body.getLocalBodyType());
        vo.setDistrictId(body.getDistrict().getId());
        vo.setDistrictName(body.getDistrict().getDistrictName());
        vo.setActive(body.getActive());

        if (body.getMandal() != null) {
            vo.setMandalId(body.getMandal().getId());
            vo.setMandalName(body.getMandal().getMandalName());
        }
        return vo;
    }

    public LocalBodyVO createLocalBody(LocalBodyVO request) {
        if (request.getLocalBodyName() == null
                || request.getLocalBodyName().isBlank()
                || request.getLocalBodyType() == null
                || request.getDistrictId() == null) {
            throw badRequest("Local body name, type and district ID are required");
        }

        String type = request.getLocalBodyType().trim().toUpperCase();

        if (!List.of("GRAM_PANCHAYAT", "MUNICIPALITY",
                "MUNICIPAL_CORPORATION", "NAGAR_PANCHAYAT").contains(type)) {
            throw badRequest("Invalid local body type");
        }

        DistrictBO district = getDistrict(request.getDistrictId());
        MandalBO mandal = null;

        if (request.getMandalId() != null) {
            mandal = getMandal(request.getMandalId());

            if (!mandal.getDistrict().getId().equals(district.getId())) {
                throw badRequest("Mandal does not belong to the selected district");
            }
        }

        if (localBodyRepository
                .existsByLocalBodyNameIgnoreCaseAndDistrict_IdAndLocalBodyTypeIgnoreCase(
                        request.getLocalBodyName().trim(), district.getId(), type)) {
            throw badRequest("Local body already exists in this district");
        }

        LocalBodyBO body = new LocalBodyBO();
        body.setLocalBodyName(request.getLocalBodyName().trim());
        body.setLocalBodyCode(request.getLocalBodyCode());
        body.setLocalBodyType(type);
        body.setDistrict(district);
        body.setMandal(mandal);
        body.setActive(true);

        return toLocalBodyVO(localBodyRepository.save(body));
    }

    // ---------------- VILLAGES ----------------

    @Transactional(readOnly = true)
    public List<VillageVO> getVillages(Long mandalId) {
        return villageRepository
                .findByMandal_IdAndActiveTrueOrderByVillageNameAsc(mandalId)
                .stream().map(this::toVillageVO).toList();
    }

    private VillageVO toVillageVO(VillageBO village) {
        VillageVO vo = new VillageVO();
        vo.setId(village.getId());
        vo.setVillageName(village.getVillageName());
        vo.setVillageCode(village.getVillageCode());
        vo.setDistrictId(village.getDistrict().getId());
        vo.setDistrictName(village.getDistrict().getDistrictName());
        vo.setMandalId(village.getMandal().getId());
        vo.setMandalName(village.getMandal().getMandalName());
        vo.setActive(village.getActive());

        if (village.getLocalBody() != null) {
            vo.setLocalBodyId(village.getLocalBody().getId());
            vo.setLocalBodyName(village.getLocalBody().getLocalBodyName());
        }
        return vo;
    }

    public VillageVO createVillage(VillageVO request) {
        if (request.getVillageName() == null || request.getVillageName().isBlank()
                || request.getDistrictId() == null || request.getMandalId() == null) {
            throw badRequest("Village name, district ID and mandal ID are required");
        }

        DistrictBO district = getDistrict(request.getDistrictId());
        MandalBO mandal = getMandal(request.getMandalId());

        if (!mandal.getDistrict().getId().equals(district.getId())) {
            throw badRequest("Mandal does not belong to the selected district");
        }

        if (villageRepository.existsByVillageNameIgnoreCaseAndMandal_Id(
                request.getVillageName().trim(), mandal.getId())) {
            throw badRequest("Village already exists in this mandal");
        }

        LocalBodyBO body = null;

        if (request.getLocalBodyId() != null) {
            body = getLocalBody(request.getLocalBodyId());

            if (!body.getDistrict().getId().equals(district.getId())) {
                throw badRequest("Local body does not belong to the selected district");
            }

            if (body.getMandal() != null
                    && !body.getMandal().getId().equals(mandal.getId())) {
                throw badRequest("Local body does not belong to the selected mandal");
            }
        }

        VillageBO village = new VillageBO();
        village.setVillageName(request.getVillageName().trim());
        village.setVillageCode(request.getVillageCode());
        village.setDistrict(district);
        village.setMandal(mandal);
        village.setLocalBody(body);
        village.setActive(true);

        return toVillageVO(villageRepository.save(village));
    }

    // ---------------- WARDS ----------------

    @Transactional(readOnly = true)
    public List<WardVO> getWards(Long localBodyId) {
        return wardRepository
                .findByLocalBody_IdAndActiveTrueOrderByWardNumberAsc(localBodyId)
                .stream().map(this::toWardVO).toList();
    }

    private WardVO toWardVO(WardBO ward) {
        WardVO vo = new WardVO();
        vo.setId(ward.getId());
        vo.setWardNumber(ward.getWardNumber());
        vo.setWardName(ward.getWardName());
        vo.setLocalBodyId(ward.getLocalBody().getId());
        vo.setLocalBodyName(ward.getLocalBody().getLocalBodyName());
        vo.setActive(ward.getActive());
        return vo;
    }

    public WardVO createWard(WardVO request) {
        if (request.getWardNumber() == null || request.getWardNumber().isBlank()
                || request.getLocalBodyId() == null) {
            throw badRequest("Ward number and local body ID are required");
        }

        LocalBodyBO body = getLocalBody(request.getLocalBodyId());
        String number = request.getWardNumber().trim();

        if (wardRepository.existsByWardNumberAndLocalBody_Id(number, body.getId())) {
            throw badRequest("Ward number already exists in this local body");
        }

        WardBO ward = new WardBO();
        ward.setWardNumber(number);
        ward.setWardName(request.getWardName());
        ward.setLocalBody(body);
        ward.setActive(true);

        return toWardVO(wardRepository.save(ward));
    }

    // ---------------- CONSTITUENCIES ----------------

    @Transactional(readOnly = true)
    public List<ConstituencyVO> getConstituencies(Long stateId, String type) {
        List<ConstituencyBO> results;

        if (type == null || type.isBlank()) {
            results = constituencyRepository
                    .findByState_IdAndActiveTrueOrderByConstituencyNameAsc(stateId);
        } else {
            String normalizedType = type.trim().toUpperCase();

            if (!List.of("ASSEMBLY", "PARLIAMENTARY").contains(normalizedType)) {
                throw badRequest("Constituency type must be ASSEMBLY or PARLIAMENTARY");
            }

            results = constituencyRepository
                    .findByState_IdAndConstituencyTypeIgnoreCase(stateId, normalizedType);
        }

        return results.stream().map(this::toConstituencyVO).toList();
    }

    private ConstituencyVO toConstituencyVO(ConstituencyBO constituency) {
        ConstituencyVO vo = new ConstituencyVO();
        vo.setId(constituency.getId());
        vo.setConstituencyName(constituency.getConstituencyName());
        vo.setConstituencyCode(constituency.getConstituencyCode());
        vo.setConstituencyType(constituency.getConstituencyType());
        vo.setStateId(constituency.getState().getId());
        vo.setStateName(constituency.getState().getStateName());
        vo.setActive(constituency.getActive());
        return vo;
    }

    public ConstituencyVO createConstituency(ConstituencyVO request) {
        if (request.getConstituencyName() == null
                || request.getConstituencyName().isBlank()
                || request.getConstituencyType() == null
                || request.getStateId() == null) {
            throw badRequest("Constituency name, type and state ID are required");
        }

        String type = request.getConstituencyType().trim().toUpperCase();

        if (!List.of("ASSEMBLY", "PARLIAMENTARY").contains(type)) {
            throw badRequest("Constituency type must be ASSEMBLY or PARLIAMENTARY");
        }

        StateBO state = getState(request.getStateId());

        if (constituencyRepository
                .existsByConstituencyNameIgnoreCaseAndConstituencyTypeIgnoreCaseAndState_Id(
                        request.getConstituencyName().trim(), type, state.getId())) {
            throw badRequest("Constituency already exists");
        }

        ConstituencyBO constituency = new ConstituencyBO();
        constituency.setConstituencyName(request.getConstituencyName().trim());
        constituency.setConstituencyCode(request.getConstituencyCode());
        constituency.setConstituencyType(type);
        constituency.setState(state);
        constituency.setActive(true);

        return toConstituencyVO(constituencyRepository.save(constituency));
    }

    // ---------------- ASSEMBLY - VILLAGE MAPPING ----------------

    public Map<String, Object> mapVillageToAssembly(Long constituencyId, Long villageId) {
        ConstituencyBO constituency = getConstituency(constituencyId);
        VillageBO village = getVillage(villageId);

        if (!"ASSEMBLY".equalsIgnoreCase(constituency.getConstituencyType())) {
            throw badRequest("Selected constituency is not an Assembly Constituency");
        }

        if (!constituency.getState().getId()
                .equals(village.getDistrict().getState().getId())) {
            throw badRequest("Village and constituency must belong to the same state");
        }

        if (assemblyVillageRepository.existsByConstituency_IdAndVillage_Id(
                constituencyId, villageId)) {
            throw badRequest("Village is already mapped to this constituency");
        }

        AssemblyConstituencyVillageBO mapping = new AssemblyConstituencyVillageBO();
        mapping.setConstituency(constituency);
        mapping.setVillage(village);
        assemblyVillageRepository.save(mapping);

        return Map.of(
                "message", "Village mapped successfully",
                "constituencyId", constituencyId,
                "villageId", villageId
        );
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAssemblyVillages(Long constituencyId) {
        return assemblyVillageRepository.findByConstituency_Id(constituencyId)
                .stream().map(mapping -> Map.<String, Object>of(
                        "mappingId", mapping.getId(),
                        "constituencyId", mapping.getConstituency().getId(),
                        "constituencyName", mapping.getConstituency().getConstituencyName(),
                        "villageId", mapping.getVillage().getId(),
                        "villageName", mapping.getVillage().getVillageName()
                )).toList();
    }

    // ---------------- ASSEMBLY - WARD MAPPING ----------------

    public Map<String, Object> mapWardToAssembly(Long constituencyId, Long wardId) {
        ConstituencyBO constituency = getConstituency(constituencyId);
        WardBO ward = getWard(wardId);

        if (!"ASSEMBLY".equalsIgnoreCase(constituency.getConstituencyType())) {
            throw badRequest("Selected constituency is not an Assembly Constituency");
        }

        Long wardStateId = ward.getLocalBody().getDistrict().getState().getId();

        if (!constituency.getState().getId().equals(wardStateId)) {
            throw badRequest("Ward and constituency must belong to the same state");
        }

        if (assemblyWardRepository.existsByConstituency_IdAndWard_Id(
                constituencyId, wardId)) {
            throw badRequest("Ward is already mapped to this constituency");
        }

        AssemblyConstituencyWardBO mapping = new AssemblyConstituencyWardBO();
        mapping.setConstituency(constituency);
        mapping.setWard(ward);
        assemblyWardRepository.save(mapping);

        return Map.of(
                "message", "Ward mapped successfully",
                "constituencyId", constituencyId,
                "wardId", wardId
        );
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAssemblyWards(Long constituencyId) {
        return assemblyWardRepository.findByConstituency_Id(constituencyId)
                .stream().map(mapping -> Map.<String, Object>of(
                        "mappingId", mapping.getId(),
                        "constituencyId", mapping.getConstituency().getId(),
                        "constituencyName", mapping.getConstituency().getConstituencyName(),
                        "wardId", mapping.getWard().getId(),
                        "wardNumber", mapping.getWard().getWardNumber(),
                        "localBodyName", mapping.getWard().getLocalBody().getLocalBodyName()
                )).toList();
    }

    // ---------------- PARLIAMENTARY - ASSEMBLY MAPPING ----------------

    public Map<String, Object> mapAssemblyToParliamentary(
            Long parliamentaryId, Long assemblyId) {

        ConstituencyBO parliamentary = getConstituency(parliamentaryId);
        ConstituencyBO assembly = getConstituency(assemblyId);

        if (!"PARLIAMENTARY".equalsIgnoreCase(parliamentary.getConstituencyType())) {
            throw badRequest("First constituency must be PARLIAMENTARY type");
        }

        if (!"ASSEMBLY".equalsIgnoreCase(assembly.getConstituencyType())) {
            throw badRequest("Second constituency must be ASSEMBLY type");
        }

        if (!parliamentary.getState().getId().equals(assembly.getState().getId())) {
            throw badRequest("Both constituencies must belong to the same state");
        }

        if (parliamentaryMappingRepository.existsByAssemblyConstituency_Id(assemblyId)) {
            throw badRequest("This Assembly Constituency is already mapped");
        }

        ParliamentaryAssemblyMappingBO mapping =
                new ParliamentaryAssemblyMappingBO();

        mapping.setParliamentaryConstituency(parliamentary);
        mapping.setAssemblyConstituency(assembly);
        parliamentaryMappingRepository.save(mapping);

        return Map.of(
                "message", "Assembly Constituency mapped successfully",
                "parliamentaryConstituencyId", parliamentaryId,
                "assemblyConstituencyId", assemblyId
        );
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getParliamentaryAssemblies(Long parliamentaryId) {
        return parliamentaryMappingRepository
                .findByParliamentaryConstituency_Id(parliamentaryId)
                .stream().map(mapping -> Map.<String, Object>of(
                        "mappingId", mapping.getId(),
                        "parliamentaryConstituencyId",
                        mapping.getParliamentaryConstituency().getId(),
                        "parliamentaryConstituencyName",
                        mapping.getParliamentaryConstituency().getConstituencyName(),
                        "assemblyConstituencyId",
                        mapping.getAssemblyConstituency().getId(),
                        "assemblyConstituencyName",
                        mapping.getAssemblyConstituency().getConstituencyName()
                )).toList();
    }
}
