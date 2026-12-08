package br.com.petweb.petweb.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.petweb.petweb.dto.ClienteAnimalDTO;
import br.com.petweb.petweb.entity.Animal;

import br.com.petweb.petweb.dto.QuantidadeCategoriaDTO;
import br.com.petweb.petweb.dto.QuantidadePorPorteDTO;

public interface AnimalRepository extends JpaRepository<Animal, Integer> {
    @Query("""
            SELECT new br.com.petweb.petweb.dto.ClienteAnimalDTO(
                a.cliente.nomeCliente,
                a.cliente.telefoneCliente,
                a.nomeAnimal
            )
            FROM Animal a
            WHERE a.cliente IS NOT NULL
            """)
    List<ClienteAnimalDTO> buscarClienteAnimal();

    @Query("""
            SELECT new br.com.petweb.petweb.dto.QuantidadePorPorteDTO(
                a.porteAnimal, COUNT(a)
            )
            FROM Animal a
            GROUP BY a.porteAnimal
            ORDER BY COUNT(a) DESC, a.porteAnimal
            """)
    List<QuantidadePorPorteDTO> contarPorPorte();

    @Query("""
            SELECT new br.com.petweb.petweb.dto.QuantidadeCategoriaDTO(
                a.racaAnimal, COUNT(a)
            )
            FROM Animal a
            GROUP BY a.racaAnimal
            ORDER BY COUNT(a) DESC, a.racaAnimal
            """)
    List<QuantidadeCategoriaDTO> contarPorRaca();

    @Query("""
            SELECT COUNT(DISTINCT a.cliente.idCliente)
            FROM Animal a
            WHERE a.cliente IS NOT NULL
            """)
    long contarClientesComAnimais();

}
