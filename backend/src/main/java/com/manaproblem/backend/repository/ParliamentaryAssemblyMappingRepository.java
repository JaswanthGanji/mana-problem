
package com.manaproblem.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manaproblem.backend.bo.ParliamentaryAssemblyMappingBO;

public interface ParliamentaryAssemblyMappingRepository
        extends JpaRepository<ParliamentaryAssemblyMappingBO, Long> {

    List<ParliamentaryAssemblyMappingBO>
        findByParliamentaryConstituency_Id(Long constituencyId);

    List<ParliamentaryAssemblyMappingBO>
        findByAssemblyConstituency_Id(Long constituencyId);

    boolean existsByAssemblyConstituency_Id(Long constituencyId);
}
