package com.dsg.nexusmod.renda.infrastructure;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.osgi.DataAccessException;
import com.dsg.nexusmod.osgi.UnitOfWork;
import com.dsg.nexusmod.renda.application.TransacaoRepository;
import com.dsg.nexusmod.renda.domain.Moeda;
import com.dsg.nexusmod.renda.domain.TipoTransacao;
import com.dsg.nexusmod.renda.domain.Transacao;

public class SqliteTransacaoRepository implements TransacaoRepository {

	private static final String TABLE = "renda_transacao";

	private static final String SELECT_BASE = "SELECT t.id, t.tipo, t.valor_cents, t.data, t.descricao, "
			+ "t.categoria, t.conta_id, c.nome AS conta_nome FROM renda_transacao t "
			+ "LEFT JOIN renda_conta c ON c.id = t.conta_id ";

	private final UnitOfWork unitOfWork;

	public SqliteTransacaoRepository(UnitOfWork unitOfWork) {
		this.unitOfWork = unitOfWork;
		RendaSchema.garantir(unitOfWork);
	}

	@Override
	public List<Transacao> buscar(String mesIso, TipoTransacao tipo, Long contaId) {
		StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1 = 1");
		List<Object> parametros = new ArrayList<>();
		if (mesIso != null && !mesIso.isBlank()) {
			sql.append(" AND substr(t.data, 1, 7) = ?");
			parametros.add(mesIso);
		}
		if (tipo != null) {
			sql.append(" AND t.tipo = ?");
			parametros.add(tipo.name());
		}
		if (contaId != null) {
			sql.append(" AND t.conta_id = ?");
			parametros.add(contaId);
		}
		sql.append(" ORDER BY t.data DESC, t.id DESC");
		return unitOfWork.queryRows(sql.toString(), this::mapear, parametros.toArray());
	}

	@Override
	public Optional<Transacao> findById(Long id) {
		if (id == null) {
			return Optional.empty();
		}
		return unitOfWork.queryRows(SELECT_BASE + "WHERE t.id = ?", this::mapear, id).stream().findFirst();
	}

	@Override
	public Transacao save(Transacao transacao) {
		long valorCentavos = Moeda.centavos(transacao.valor());
		if (transacao.id() == null) {
			unitOfWork.update("INSERT INTO " + TABLE
					+ " (tipo, valor_cents, data, descricao, categoria, conta_id) VALUES (?, ?, ?, ?, ?, ?)",
					transacao.tipo().name(), valorCentavos, transacao.data().toString(), transacao.descricao(),
					transacao.categoria(), transacao.contaId());
			List<Long> ids = unitOfWork.queryRows("SELECT last_insert_rowid() AS id",
					row -> row.longValue("id"));
			Long id = ids.isEmpty() ? null : ids.get(0);
			if (id == null) {
				throw new DataAccessException("Não foi possível obter o id da transação inserida");
			}
			return findById(id)
					.orElseThrow(() -> new DataAccessException("Transação não encontrada após inserção: " + id));
		}
		unitOfWork.update("UPDATE " + TABLE
				+ " SET tipo = ?, valor_cents = ?, data = ?, descricao = ?, categoria = ?, conta_id = ? WHERE id = ?",
				transacao.tipo().name(), valorCentavos, transacao.data().toString(), transacao.descricao(),
				transacao.categoria(), transacao.contaId(), transacao.id());
		return findById(transacao.id())
				.orElseThrow(() -> new DataAccessException("Transação não encontrada: " + transacao.id()));
	}

	@Override
	public void deleteById(Long id) {
		if (id != null) {
			unitOfWork.update("DELETE FROM " + TABLE + " WHERE id = ?", id);
		}
	}

	@Override
	public long countByConta(Long contaId) {
		if (contaId == null) {
			return 0L;
		}
		List<Long> totais = unitOfWork.queryRows("SELECT COUNT(*) AS total FROM " + TABLE + " WHERE conta_id = ?",
				row -> row.longValue("total"), contaId);
		return totais.isEmpty() || totais.get(0) == null ? 0L : totais.get(0);
	}

	private Transacao mapear(UnitOfWork.RowReader row) {
		return new Transacao(row.longValue("id"), TipoTransacao.valueOf(row.string("tipo")),
				Moeda.deCentavos(row.longValue("valor_cents")), java.time.LocalDate.parse(row.string("data")),
				row.string("descricao"), row.string("categoria"), row.longValue("conta_id"), row.string("conta_nome"));
	}
}
