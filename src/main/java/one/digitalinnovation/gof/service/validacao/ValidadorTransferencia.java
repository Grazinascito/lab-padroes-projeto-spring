package one.digitalinnovation.gof.service.validacao;

import one.digitalinnovation.gof.model.Transferencia;

/**
 * Elo da <b>Chain of Responsibility</b>. Cada validador confere uma regra e, se
 * estiver tudo certo, passa a transferência para o próximo.
 */
public abstract class ValidadorTransferencia {

	private ValidadorTransferencia proximo;

	/**
	 * Define o próximo elo e o devolve, para permitir montar a cadeia em sequência.
	 */
	public ValidadorTransferencia setProximo(ValidadorTransferencia proximo) {
		this.proximo = proximo;
		return proximo;
	}

	public void validar(Transferencia transferencia) {
		verificar(transferencia);
		if (proximo != null) {
			proximo.validar(transferencia);
		}
	}

	protected abstract void verificar(Transferencia transferencia);

}
