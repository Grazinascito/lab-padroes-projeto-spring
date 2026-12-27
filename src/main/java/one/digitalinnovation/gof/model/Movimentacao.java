package one.digitalinnovation.gof.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Linha do extrato. O valor é negativo quando o dinheiro sai da conta.
 */
@Entity
public class Movimentacao {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonIgnore
	private Long id;
	@JsonIgnore
	private Long contaId;
	private String descricao;
	private BigDecimal valor;
	private LocalDateTime data;

	protected Movimentacao() {
	}

	public Movimentacao(Long contaId, String descricao, BigDecimal valor) {
		this.contaId = contaId;
		this.descricao = descricao;
		this.valor = valor;
		this.data = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public Long getContaId() {
		return contaId;
	}

	public String getDescricao() {
		return descricao;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public LocalDateTime getData() {
		return data;
	}

}
