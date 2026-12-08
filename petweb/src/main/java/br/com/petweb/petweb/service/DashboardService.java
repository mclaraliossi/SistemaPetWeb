package br.com.petweb.petweb.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.petweb.petweb.dto.DashboardDTO;
import br.com.petweb.petweb.dto.QuantidadeCategoriaDTO;
import br.com.petweb.petweb.dto.QuantidadeMensalDTO;
import br.com.petweb.petweb.dto.QuantidadePorPorteDTO;
import br.com.petweb.petweb.dto.ResumoPedidoMensalDTO;
import br.com.petweb.petweb.dto.ValorMensalDTO;
import br.com.petweb.petweb.repository.AnimalRepository;
import br.com.petweb.petweb.repository.ClienteRepository;
import br.com.petweb.petweb.repository.ConsultaRepository;
import br.com.petweb.petweb.repository.PedidoRepository;
import br.com.petweb.petweb.repository.ProdutoRepository;
import br.com.petweb.petweb.repository.VeterinarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ClienteRepository clienteRepository;
    private final AnimalRepository animalRepository;
    private final VeterinarioRepository veterinarioRepository;
    private final ConsultaRepository consultaRepository;
    private final ProdutoRepository produtoRepository;
    private final PedidoRepository pedidoRepository;

    private static final int MESES_EXIBIDOS = 6;
    private static final DateTimeFormatter FORMATO_MES =
            DateTimeFormatter.ofPattern("MMM/yyyy", Locale.forLanguageTag("pt-BR"));

    @Transactional(readOnly = true)
    public DashboardDTO carregar(YearMonth mesAtual) {
        return carregar(mesAtual, MESES_EXIBIDOS);
    }

    @Transactional(readOnly = true)
    public DashboardDTO carregar(YearMonth mesAtual, int periodoMeses) {
        if (periodoMeses != 3 && periodoMeses != 6 && periodoMeses != 12) {
            periodoMeses = MESES_EXIBIDOS;
        }
        YearMonth primeiroMes = mesAtual.minusMonths(periodoMeses - 1);
        YearMonth mesSeguinte = mesAtual.plusMonths(1);

        Map<YearMonth, ResumoPedidoMensalDTO> pedidos = new TreeMap<>();
        for (ResumoPedidoMensalDTO resumo : pedidoRepository.resumirPorMes(
                primeiroMes.atDay(1), mesSeguinte.atDay(1))) {
            pedidos.put(YearMonth.of(resumo.getAno(), resumo.getMes()), resumo);
        }

        Map<YearMonth, Long> consultas = new TreeMap<>();
        for (QuantidadeMensalDTO resumo : consultaRepository.contarPorMes(
                primeiroMes.atDay(1).atStartOfDay(), mesSeguinte.atDay(1).atStartOfDay())) {
            consultas.put(YearMonth.of(resumo.getAno(), resumo.getMes()), resumo.getQuantidade());
        }

        LocalDate inicio = primeiroMes.atDay(1);
        LocalDate fim = mesSeguinte.atDay(1);
        Map<YearMonth, Double> valoresConsultas = new TreeMap<>();
        for (ValorMensalDTO resumo : consultaRepository.somarValoresPorMes(
                inicio.atStartOfDay(), fim.atStartOfDay())) {
            valoresConsultas.put(YearMonth.of(resumo.getAno(), resumo.getMes()),
                    resumo.getValorTotal() == null ? 0.0 : resumo.getValorTotal());
        }

        List<String> meses = new ArrayList<>();
        List<Long> pedidosPorMes = new ArrayList<>();
        List<Long> consultasPorMes = new ArrayList<>();
        List<Double> valoresPorMes = new ArrayList<>();
        double valorPedidosPeriodo = 0.0;
        List<Double> valoresConsultasPorMes = new ArrayList<>();

        // Inclui meses sem registros com valor zero e mantém a ordem cronológica.
        for (int i = 0; i < periodoMeses; i++) {
            YearMonth mes = primeiroMes.plusMonths(i);
            ResumoPedidoMensalDTO resumo = pedidos.get(mes);
            double valor = resumo == null || resumo.getValorTotal() == null
                    ? 0.0 : resumo.getValorTotal();

            meses.add(mes.format(FORMATO_MES));
            pedidosPorMes.add(resumo == null ? 0L : resumo.getQuantidade());
            consultasPorMes.add(consultas.getOrDefault(mes, 0L));
            valoresPorMes.add(valor);
            valorPedidosPeriodo += valor;
            valoresConsultasPorMes.add(valoresConsultas.getOrDefault(mes, 0.0));
        }

        // O porte é texto livre no cadastro: consolida diferenças de caixa e espaços.
        Map<String, Long> portes = new TreeMap<>();
        for (QuantidadePorPorteDTO registro : animalRepository.contarPorPorte()) {
            String porte = registro.getPorte();
            porte = porte == null || porte.isBlank() ? "não informado"
                    : porte.strip().toLowerCase(Locale.forLanguageTag("pt-BR"));
            portes.merge(porte, registro.getQuantidade(), Long::sum);
        }
        List<QuantidadePorPorteDTO> animaisPorPorte = new ArrayList<>();
        portes.forEach((porte, quantidade) -> animaisPorPorte.add(new QuantidadePorPorteDTO(
                porte.substring(0, 1).toUpperCase(Locale.forLanguageTag("pt-BR")) + porte.substring(1),
                quantidade)));

        long pedidosPeriodo = pedidosPorMes.stream().mapToLong(Long::longValue).sum();
        long consultasPeriodo = consultasPorMes.stream().mapToLong(Long::longValue).sum();
        double valorConsultasPeriodo = valoresConsultasPorMes.stream().mapToDouble(Double::doubleValue).sum();
        PageRequest topCinco = PageRequest.of(0, 5);

        return new DashboardDTO(clienteRepository.count(), animalRepository.count(),
                veterinarioRepository.count(), consultaRepository.count(), produtoRepository.count(),
                pedidoRepository.count(), valorPedidosPeriodo, meses, pedidosPorMes,
                consultasPorMes, valoresPorMes, animaisPorPorte,
                animalRepository.contarClientesComAnimais(), pedidosPeriodo, consultasPeriodo,
                pedidoRepository.somarItensNoPeriodo(inicio, fim), valorConsultasPeriodo,
                pedidosPeriodo == 0 ? 0.0 : valorPedidosPeriodo / pedidosPeriodo,
                valoresConsultasPorMes, agruparCategorias(animalRepository.contarPorRaca()),
                agruparCategorias(produtoRepository.contarPorMarca()),
                produtoRepository.buscarMaisVendidos(inicio, fim, topCinco),
                pedidoRepository.buscarClientesComMaisPedidos(inicio, fim, topCinco),
                consultaRepository.buscarVeterinariosComMaisConsultas(inicio.atStartOfDay(), fim.atStartOfDay(), topCinco),
                periodoMeses);
    }
    // Consolida diferenças de caixa e espaços, sem alterar os cadastros.
    private List<QuantidadeCategoriaDTO> agruparCategorias(List<QuantidadeCategoriaDTO> registros) {
        Map<String, Long> categorias = new TreeMap<>();
        for (QuantidadeCategoriaDTO registro : registros) {
            String categoria = registro.getCategoria();
            categoria = categoria == null || categoria.isBlank() ? "não informado"
                    : categoria.strip().toLowerCase(Locale.forLanguageTag("pt-BR"));
            categorias.merge(categoria, registro.getQuantidade(), Long::sum);
        }
        return categorias.entrySet().stream()
                .map(e -> new QuantidadeCategoriaDTO(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(QuantidadeCategoriaDTO::getQuantidade).reversed()
                        .thenComparing(QuantidadeCategoriaDTO::getCategoria))
                .toList();
    }
}
