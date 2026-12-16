package com.dsg.nexusmod.renda.infrastructure;

import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.osgi.DataAccessException;
import com.dsg.nexusmod.osgi.UnitOfWork;
import com.dsg.nexusmod.renda.application.ContaRepository;
import com.dsg.nexusmod.renda.domain.Conta;
import com.dsg.nexusmod.renda.domain.Moeda;

public class SqliteContaRepository implements ContaRepository {

	private static final String TABLE = "renda_conta";
	private static final String SELECT_BASE = "SELECT c.id, c.nome, c.saldo_inicial_cents, "
			+ "c.saldo_inicial_cents + COALESCE(SUM(CASE t.tipo WHEN 'ENTRADA' THEN t.valor_cents "
			+ "ELSE -t.valor_cents END), 0) AS saldo_atual_cents "
			+ "FROM renda_conta c LEFT JOIN renda_transacao t ON t.conta_id = c.id ";

	private final UnitOfWork unitOfWork;

	public SqliteContaRepository(UnitOfWork unitOfWork) {
		this.unitOfWork = unitOfWork;
		RendaSchema.garantir(unitOfWork);
	}

	@Override
	public List<Conta> findAll() {
		return unitOfWork.queryRows(SELECT_BASE
				+ "GROUP BY c.id, c.nome, c.saldo_inicial_cents ORDER BY lower(c.nome), c.nome", this::mapear);
	}

	@Override
	public Optional<Conta> findById(Long id) {
		if (id == null) {
			return Optional.empty();
		}
		return unitOfWork.queryRows(SELECT_BASE
				+ "WHERE c.id = ? GROUP BY c.id, c.nome, c.saldo_inicial_cents", this::mapear, id)
				.stream().findFirst();
	}

	@Override
	public Optional<Conta> findByNomeIgnoreCase(String nome) {
		if (nome == null || nome.isBlank()) {
			return Optional.empty();
		}
		return unitOfWork.queryRows(SELECT_BASE
				+ "WHERE lower(trim(c.nome)) = lower(trim(?)) GROUP BY c.id, c.nome, c.saldo_inicial_cents "
				+ "LIMIT 1", this::mapear, nome).stream().findFirst();
	}

	@Override
	public Conta save(Conta conta) {
		long saldoInicialCentavos = Moeda.centavos(conta.saldoInicial());
		if (conta.id() == null) {
			unitOfWork.update("INSERT INTO " + TABLE + " (nome, saldo_inicial_cents) VALUES (?, ?)", conta.nome(),
					saldoInicialCentavos);
			List<Long> ids = unitOfWork.queryRows("SELECT last_insert_rowid() AS id",
					row -> row.longValue("id"));
			Long id = ids.isEmpty() ? null : ids.get(0);
			if (id == null) {
				throw new DataAccessException("Não foi possível obter o id da conta inserida");
			}
			return new Conta(id, conta.nome(), conta.saldoInicial(), conta.saldoInicial());
		}
		unitOfWork.update("UPDATE " + TABLE + " SET nome = ?, saldo_inicial_cents = ? WHERE id = ?", conta.nome(),
				saldoInicialCentavos, conta.id());
		return findById(conta.id())
				.orElseThrow(() -> new DataAccessException("Conta não encontrada após atualização: " + conta.id()));
	}

	@Override
	public void deleteById(Long id) {
		if (id != null) {
			unitOfWork.update("DELETE FROM " + TABLE + " WHERE id = ?", id);
		}
	}

	private Conta mapear(UnitOfWork.RowReader row) {
		return new Conta(row.longValue("id"), row.string("nome"), Moeda.deCentavos(row.longValue("saldo_inicial_cents")),
				Moeda.deCentavos(row.longValue("saldo_atual_cents")));
	}
}
