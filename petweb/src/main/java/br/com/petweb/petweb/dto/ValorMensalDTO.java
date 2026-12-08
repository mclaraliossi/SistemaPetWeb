package br.com.petweb.petweb.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ValorMensalDTO {
    private Integer ano;
    private Integer mes;
    private Double valorTotal;
}
