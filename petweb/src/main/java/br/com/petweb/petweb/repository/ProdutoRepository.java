package br.com.petweb.petweb.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.petweb.petweb.entity.Produto;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.petweb.petweb.dto.QuantidadeCategoriaDTO;
import br.com.petweb.petweb.dto.RankingProdutoDTO;

public interface ProdutoRepository extends JpaRepository<Produto, Integer> {

    @Query("""
            SELECT new br.com.petweb.petweb.dto.QuantidadeCategoriaDTO(
                p.marcaProduto,
                COUNT(p)
            )
            FROM Produto p
            GROUP BY p.marcaProduto
            ORDER BY COUNT(p) DESC, p.marcaProduto
            """)
    List<QuantidadeCategoriaDTO> contarPorMarca();

    @Query("""
            SELECT new br.com.petweb.petweb.dto.RankingProdutoDTO(
                p.idProduto,
                p.descricaoProduto,
                p.marcaProduto,
                SUM(i.quantidade),
                SUM(i.subtotal)
            )
            FROM Produto p
            JOIN p.itens i
            JOIN i.pedido ped
            WHERE ped.dataPedido >= :inicio
            AND ped.dataPedido < :fim
            GROUP BY p.idProduto,
                     p.descricaoProduto,
                     p.marcaProduto
            ORDER BY SUM(i.quantidade) DESC, p.idProduto
            """)
    List<RankingProdutoDTO> buscarMaisVendidos(
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim,
            Pageable limite);

}
