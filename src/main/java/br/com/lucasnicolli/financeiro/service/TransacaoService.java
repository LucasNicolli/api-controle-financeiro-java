package br.com.lucasnicolli.financeiro.service;

import br.com.lucasnicolli.financeiro.dto.ResumoMensalResponse;
import br.com.lucasnicolli.financeiro.dto.TransacaoRequest;
import br.com.lucasnicolli.financeiro.dto.TransacaoResponse;
import br.com.lucasnicolli.financeiro.exception.TransacaoNaoEncontradaException;
import br.com.lucasnicolli.financeiro.model.TipoTransacao;
import br.com.lucasnicolli.financeiro.model.Transacao;
import br.com.lucasnicolli.financeiro.repository.TransacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class TransacaoService {

    private final TransacaoRepository repository;

    public TransacaoService(TransacaoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public TransacaoResponse cadastrar(TransacaoRequest request) {
        Transacao transacao = new Transacao(
                request.descricao(), request.valor(), request.tipo(),
                request.categoria(), request.data());
        return TransacaoResponse.de(repository.save(transacao));
    }

    @Transactional(readOnly = true)
    public List<TransacaoResponse> listar(TipoTransacao tipo, String categoria,
                                          LocalDate inicio, LocalDate fim) {
        List<Transacao> transacoes;
        if (inicio != null && fim != null) {
            transacoes = repository.findByDataBetweenOrderByDataAsc(inicio, fim);
        } else if (tipo != null) {
            transacoes = repository.findByTipo(tipo);
        } else if (categoria != null && !categoria.isBlank()) {
            transacoes = repository.findByCategoriaIgnoreCase(categoria);
        } else {
            transacoes = repository.findAll();
        }
        return transacoes.stream().map(TransacaoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public TransacaoResponse buscarPorId(Long id) {
        return TransacaoResponse.de(buscarEntidade(id));
    }

    @Transactional
    public TransacaoResponse atualizar(Long id, TransacaoRequest request) {
        Transacao transacao = buscarEntidade(id);
        transacao.setDescricao(request.descricao());
        transacao.setValor(request.valor());
        transacao.setTipo(request.tipo());
        transacao.setCategoria(request.categoria());
        transacao.setData(request.data());
        return TransacaoResponse.de(repository.save(transacao));
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public ResumoMensalResponse resumoMensal(int ano, int mes) {
        YearMonth anoMes = YearMonth.of(ano, mes);
        LocalDate inicio = anoMes.atDay(1);
        LocalDate fim = anoMes.atEndOfMonth();

        BigDecimal receitas = repository.somarPorTipoNoPeriodo(TipoTransacao.RECEITA, inicio, fim);
        BigDecimal despesas = repository.somarPorTipoNoPeriodo(TipoTransacao.DESPESA, inicio, fim);

        return new ResumoMensalResponse(ano, mes, receitas, despesas, receitas.subtract(despesas));
    }

    private Transacao buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TransacaoNaoEncontradaException(id));
    }
}
