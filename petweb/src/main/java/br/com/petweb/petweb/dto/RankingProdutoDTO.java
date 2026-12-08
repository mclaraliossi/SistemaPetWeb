package br.com.petweb.petweb.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RankingProdutoDTO {
    private Integer id;
    private String descricao;
    private String marca;
    private Long quantidade;
    private Double valorTotal;
}
