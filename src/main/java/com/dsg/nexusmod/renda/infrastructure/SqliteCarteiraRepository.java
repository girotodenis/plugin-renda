package com.dsg.nexusmod.renda.infrastructure;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.osgi.UnitOfWork;
import com.dsg.nexusmod.renda.application.CarteiraRepository;
import com.dsg.nexusmod.renda.domain.Carteira;

/**
 * Repositório SQLite via {@link UnitOfWork} puro, sem expor JDBC à aplicação.
 */
public class SqliteCarteiraRepository implements CarteiraRepository {

	private static final String TABLE = "renda_carteira";

	private final UnitOfWork unitOfWork;

	public SqliteCarteiraRepository(UnitOfWork unitOfWork) {
		this.unitOfWork = unitOfWork;
		unitOfWork.update("CREATE TABLE IF NOT EXISTS " + TABLE
				+ " (id INTEGER PRIMARY KEY, nome TEXT, descricao TEXT, valor_investido TEXT, rentabilidade TEXT)");
	}

	@Override
	public List<Carteira> findAll() {
		return unitOfWork.queryRows("SELECT id, nome, descricao, valor_investido, rentabilidade FROM " + TABLE
				+ " ORDER BY nome", row -> new Carteira(
						row.longValue("id"),
						row.string("nome"),
						row.string("descricao"),
						row.string("valor_investido"),
						row.string("rentabilidade")));
	}

	@Override
	public Optional<Carteira> findById(Long id) {
		if (id == null) {
			return Optional.empty();
		}
		return unitOfWork.queryRows("SELECT id, nome, descricao, valor_investido, rentabilidade FROM " + TABLE
				+ " WHERE id = ?", row -> new Carteira(
						row.longValue("id"),
						row.string("nome"),
						row.string("descricao"),
						row.string("valor_investido"),
						row.string("rentabilidade")), id).stream().findFirst();
	}

	@Override
	public Carteira save(Carteira carteira) {
		if (carteira.getId() == null) {
			long id = nextId();
			carteira.setId(id);
		}
		unitOfWork.update("INSERT INTO " + TABLE
				+ " (id, nome, descricao, valor_investido, rentabilidade) VALUES (?, ?, ?, ?, ?) "
				+ "ON CONFLICT(id) DO UPDATE SET nome = excluded.nome, descricao = excluded.descricao, "
				+ "valor_investido = excluded.valor_investido, rentabilidade = excluded.rentabilidade",
				carteira.getId(), carteira.getNome(), carteira.getDescricao(), carteira.getValorInvestido(),
				carteira.getRentabilidade());
		return carteira;
	}

	private long nextId() {
		List<Long> ids = unitOfWork.queryRows("SELECT COALESCE(MAX(id), 0) + 1 AS next_id FROM " + TABLE,
				row -> row.longValue("next_id"));
		return ids.isEmpty() || ids.get(0) == null ? 1L : ids.get(0);
	}

	@Override
	public void deleteById(Long id) {
		if (id != null) {
			unitOfWork.update("DELETE FROM " + TABLE + " WHERE id = ?", id);
		}
	}
}
