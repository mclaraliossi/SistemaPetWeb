package br.com.petweb.petweb.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.petweb.petweb.entity.Consulta;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.petweb.petweb.dto.QuantidadeMensalDTO;
import br.com.petweb.petweb.dto.RankingPessoaDTO;
import br.com.petweb.petweb.dto.ValorMensalDTO;

public interface ConsultaRepository extends JpaRepository<Consulta, Integer> {
    
    @Query("""
    SELECT new br.com.petweb.petweb.dto.QuantidadeMensalDTO(
        EXTRACT(YEAR FROM c.dataehoraConsulta),
        EXTRACT(MONTH FROM c.dataehoraConsulta),
        COUNT(c)
    )
    FROM Consulta c
    WHERE c.dataehoraConsulta >= :inicio
    AND c.dataehoraConsulta < :fim
    GROUP BY EXTRACT(YEAR FROM c.dataehoraConsulta),
             EXTRACT(MONTH FROM c.dataehoraConsulta)
    ORDER BY EXTRACT(YEAR FROM c.dataehoraConsulta),
             EXTRACT(MONTH FROM c.dataehoraConsulta)
    """)
List<QuantidadeMensalDTO> contarPorMes(
    @Param("inicio") LocalDateTime inicio,
    @Param("fim") LocalDateTime fim
);


@Query("""
    SELECT new br.com.petweb.petweb.dto.ValorMensalDTO(
        EXTRACT(YEAR FROM c.dataehoraConsulta),
        EXTRACT(MONTH FROM c.dataehoraConsulta),
        SUM(c.valorConsulta)
    )
    FROM Consulta c
    WHERE c.dataehoraConsulta >= :inicio
    AND c.dataehoraConsulta < :fim
    GROUP BY EXTRACT(YEAR FROM c.dataehoraConsulta),
             EXTRACT(MONTH FROM c.dataehoraConsulta)
    """)
List<ValorMensalDTO> somarValoresPorMes(
    @Param("inicio") LocalDateTime inicio,
    @Param("fim") LocalDateTime fim
);


@Query("""
    SELECT new br.com.petweb.petweb.dto.RankingPessoaDTO(
        v.idVeterinario,
        v.nomeVeterinario,
        COUNT(c)
    )
    FROM Consulta c
    JOIN c.veterinario v
    WHERE c.dataehoraConsulta >= :inicio
    AND c.dataehoraConsulta < :fim
    GROUP BY v.idVeterinario, v.nomeVeterinario
    ORDER BY COUNT(c) DESC, v.idVeterinario
    """)
List<RankingPessoaDTO> buscarVeterinariosComMaisConsultas(
    @Param("inicio") LocalDateTime inicio,
    @Param("fim") LocalDateTime fim,
    Pageable limite
);
}
