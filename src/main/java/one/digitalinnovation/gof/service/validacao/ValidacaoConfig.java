package one.digitalinnovation.gof.service.validacao;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ValidacaoConfig {

	// O primeiro elo é o único que o restante do sistema conhece.
	@Bean
	public ValidadorTransferencia validadorTransferencia() {
		ValidadorTransferencia primeiro = new ValidadorContas();
		primeiro.setProximo(new ValidadorLimite()).setProximo(new ValidadorSaldo());
		return primeiro;
	}

}
