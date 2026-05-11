package com.inteltrack.objetivo.repository;

import com.inteltrack.objetivo.entity.AliasPersona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AliasPersonaRepository extends JpaRepository<AliasPersona, Long> {

    List<AliasPersona> findByPersonaId(Long personaId);

    List<AliasPersona> findByAliasContainingIgnoreCase(String alias);

    void deleteByPersonaId(Long personaId);
}
