package br.com.lucasnicolli.financeiro.repository;

import br.com.lucasnicolli.financeiro.model.TipoTransacao;
import br.com.lucasnicolli.financeiro.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {

    List<Transacao> findByTipo(TipoTransacao tipo);

    List<Transacao> findByCategoriaIgnoreCase(String categoria);

    List<Transacao> findByDataBetweenOrderByDataAsc(LocalDate inicio, LocalDate fim);

    @Query("SELECT COALESCE(SUM(t.valor), 0) FROM Transacao t " +
           "WHERE t.tipo = :tipo AND t.data BETWEEN :inicio AND :fim")
    BigDecimal somarPorTipoNoPeriodo(@Param("tipo") TipoTransacao tipo,
                                     @Param("inicio") LocalDate inicio,
                                     @Param("fim") LocalDate fim);
}
