package one.digitalinnovation.gof.model;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MovimentacaoRepository extends CrudRepository<Movimentacao, Long> {

	List<Movimentacao> findByContaIdOrderByIdAsc(Long contaId);

}
