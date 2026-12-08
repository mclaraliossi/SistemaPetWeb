package br.com.petweb.petweb.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RankingPessoaDTO {
    private Integer id;
    private String nome;
    private Long quantidade;
}
