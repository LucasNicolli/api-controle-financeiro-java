package br.com.lucasnicolli.financeiro.service;

import br.com.lucasnicolli.financeiro.dto.ResumoMensalResponse;
import br.com.lucasnicolli.financeiro.dto.TransacaoRequest;
import br.com.lucasnicolli.financeiro.dto.TransacaoResponse;
import br.com.lucasnicolli.financeiro.exception.TransacaoNaoEncontradaException;
import br.com.lucasnicolli.financeiro.model.TipoTransacao;
import br.com.lucasnicolli.financeiro.model.Transacao;
import br.com.lucasnicolli.financeiro.repository.TransacaoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransacaoServiceTest {

    @Mock
    private TransacaoRepository repository;

    @InjectMocks
    private TransacaoService service;

    @Test
    void deveCadastrarTransacao() {
        TransacaoRequest request = new TransacaoRequest(
                "Salário", new BigDecimal("5462.00"), TipoTransacao.RECEITA,
                "Trabalho", LocalDate.of(2026, 12, 5));
        when(repository.save(any(Transacao.class))).thenAnswer(inv -> inv.getArgument(0));

        TransacaoResponse response = service.cadastrar(request);

        assertEquals("Salário", response.descricao());
        assertEquals(TipoTransacao.RECEITA, response.tipo());
        verify(repository).save(any(Transacao.class));
    }

    @Test
    void deveCalcularResumoMensalComSaldoPositivo() {
        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 31);
        when(repository.somarPorTipoNoPeriodo(TipoTransacao.RECEITA, inicio, fim))
                .thenReturn(new BigDecimal("6000.00"));
        when(repository.somarPorTipoNoPeriodo(TipoTransacao.DESPESA, inicio, fim))
                .thenReturn(new BigDecimal("2500.00"));

        ResumoMensalResponse resumo = service.resumoMensal(2026, 12);

        assertEquals(new BigDecimal("3500.00"), resumo.saldo());
    }

    @Test
    void deveLancarExcecaoQuandoTransacaoNaoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(TransacaoNaoEncontradaException.class, () -> service.buscarPorId(99L));
    }
}
