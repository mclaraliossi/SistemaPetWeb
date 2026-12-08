package br.com.petweb.petweb.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.petweb.petweb.entity.Pedido;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.petweb.petweb.dto.RankingPessoaDTO;
import br.com.petweb.petweb.dto.ResumoPedidoMensalDTO;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    @Query("""
            SELECT new br.com.petweb.petweb.dto.ResumoPedidoMensalDTO(
                EXTRACT(YEAR FROM p.dataPedido),
                EXTRACT(MONTH FROM p.dataPedido),
                COUNT(p),
                SUM(p.totalPedido)
            )
            FROM Pedido p
            WHERE p.dataPedido >= :inicio
            AND p.dataPedido < :fim
            GROUP BY EXTRACT(YEAR FROM p.dataPedido),
                     EXTRACT(MONTH FROM p.dataPedido)
            ORDER BY EXTRACT(YEAR FROM p.dataPedido),
                     EXTRACT(MONTH FROM p.dataPedido)
            """)
    List<ResumoPedidoMensalDTO> resumirPorMes(
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim);

    @Query("""
            SELECT new br.com.petweb.petweb.dto.RankingPessoaDTO(
                c.idCliente,
                c.nomeCliente,
                COUNT(p)
            )
            FROM Pedido p
            JOIN p.cliente c
            WHERE p.dataPedido >= :inicio
            AND p.dataPedido < :fim
            GROUP BY c.idCliente, c.nomeCliente
            ORDER BY COUNT(p) DESC, c.idCliente
            """)
    List<RankingPessoaDTO> buscarClientesComMaisPedidos(
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim,
            Pageable limite);

    @Query("""
            SELECT COALESCE(SUM(i.quantidade), 0L)
            FROM Pedido p
            JOIN p.itens i
            WHERE p.dataPedido >= :inicio
            AND p.dataPedido < :fim
            """)
    long somarItensNoPeriodo(
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim);
}
