package com.dsg.nexusmod.renda.infrastructure;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.dsg.nexusmod.osgi.DataAccessException;
import com.dsg.nexusmod.osgi.UnitOfWork;
import com.dsg.nexusmod.renda.application.InvestimentoRepository;
import com.dsg.nexusmod.renda.domain.Investimento;
import com.dsg.nexusmod.renda.domain.Moeda;

public class SqliteInvestimentoRepository implements InvestimentoRepository {

	private static final String TABLE = "renda_investimento";

	private static final String SELECT_BASE = "SELECT i.id, i.ativo, i.conta_id, c.nome AS conta_nome, "
			+ "i.valor_atual_cents, i.atualizado_em FROM renda_investimento i "
			+ "LEFT JOIN renda_conta c ON c.id = i.conta_id ";

	private final UnitOfWork unitOfWork;

	public SqliteInvestimentoRepository(UnitOfWork unitOfWork) {
		this.unitOfWork = unitOfWork;
		RendaSchema.garantir(unitOfWork);
	}

	@Override
	public List<Investimento> findAll() {
		return unitOfWork.queryRows(SELECT_BASE + "ORDER BY lower(c.nome), lower(i.ativo), i.id", this::mapear);
	}

	@Override
	public Optional<Investimento> findById(Long id) {
		if (id == null) {
			return Optional.empty();
		}
		return unitOfWork.queryRows(SELECT_BASE + "WHERE i.id = ?", this::mapear, id).stream().findFirst();
	}

	@Override
	public Investimento save(Investimento investimento) {
		long valorCentavos = Moeda.centavos(investimento.valorAtual());
		String atualizadoEm = investimento.atualizadoEm().toString();
		if (investimento.id() == null) {
			unitOfWork.update("INSERT INTO " + TABLE
					+ " (ativo, conta_id, valor_atual_cents, atualizado_em) VALUES (?, ?, ?, ?)", investimento.ativo(),
					investimento.contaId(), valorCentavos, atualizadoEm);
			List<Long> ids = unitOfWork.queryRows("SELECT last_insert_rowid() AS id",
					row -> row.longValue("id"));
			Long id = ids.isEmpty() ? null : ids.get(0);
			if (id == null) {
				throw new DataAccessException("Não foi possível obter o id do investimento inserido");
			}
			return findById(id).orElseThrow(
					() -> new DataAccessException("Investimento não encontrado após inserção: " + id));
		}
		unitOfWork.update("UPDATE " + TABLE
				+ " SET ativo = ?, conta_id = ?, valor_atual_cents = ?, atualizado_em = ? WHERE id = ?",
				investimento.ativo(), investimento.contaId(), valorCentavos, atualizadoEm, investimento.id());
		return findById(investimento.id())
				.orElseThrow(() -> new DataAccessException("Investimento não encontrado: " + investimento.id()));
	}

	@Override
	public Investimento atualizarValor(Long id, BigDecimal valorAtual) {
		unitOfWork.update("UPDATE " + TABLE + " SET valor_atual_cents = ?, atualizado_em = ? WHERE id = ?",
				Moeda.centavos(valorAtual), LocalDate.now().toString(), id);
		return findById(id)
				.orElseThrow(() -> new DataAccessException("Investimento não encontrado: " + id));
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

	private Investimento mapear(UnitOfWork.RowReader row) {
		String atualizadoEm = row.string("atualizado_em");
		return new Investimento(row.longValue("id"), row.string("ativo"), row.longValue("conta_id"),
				row.string("conta_nome"), Moeda.deCentavos(row.longValue("valor_atual_cents")),
				atualizadoEm == null || atualizadoEm.isBlank() ? LocalDate.now() : LocalDate.parse(atualizadoEm));
	}
}
