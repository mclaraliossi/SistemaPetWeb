package br.com.petweb.petweb.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DashboardDTO {
    private long totalClientes;
    private long totalAnimais;
    private long totalVeterinarios;
    private long totalConsultas;
    private long totalProdutos;
    private long totalPedidos;
    private double valorPedidosPeriodo;
    private List<String> meses;
    private List<Long> pedidosPorMes;
    private List<Long> consultasPorMes;
    private List<Double> valoresPorMes;
    private List<QuantidadePorPorteDTO> animaisPorPorte;
    private long clientesComAnimais;
    private long pedidosPeriodo;
    private long consultasPeriodo;
    private long itensPeriodo;
    private double valorConsultasPeriodo;
    private double ticketMedioPedido;
    private List<Double> valoresConsultasPorMes;
    private List<QuantidadeCategoriaDTO> animaisPorRaca;
    private List<QuantidadeCategoriaDTO> produtosPorMarca;
    private List<RankingProdutoDTO> produtosMaisVendidos;
    private List<RankingPessoaDTO> clientesComMaisPedidos;
    private List<RankingPessoaDTO> veterinariosComMaisConsultas;
    private int periodoMeses;
}
