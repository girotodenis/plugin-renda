package com.dsg.nexusmod.renda.infrastructure;

import com.dsg.nexusmod.osgi.UnitOfWork;

final class RendaSchema {

	private RendaSchema() {
	}

	static void garantir(UnitOfWork unitOfWork) {
		unitOfWork.update("CREATE TABLE IF NOT EXISTS renda_conta (id INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "nome TEXT NOT NULL, saldo_inicial_cents INTEGER NOT NULL DEFAULT 0)");
		unitOfWork.update("CREATE TABLE IF NOT EXISTS renda_transacao (id INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "tipo TEXT NOT NULL, valor_cents INTEGER NOT NULL, data TEXT NOT NULL, descricao TEXT, "
				+ "categoria TEXT, conta_id INTEGER NOT NULL)");
		unitOfWork.update("CREATE TABLE IF NOT EXISTS renda_investimento (id INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "ativo TEXT NOT NULL, conta_id INTEGER NOT NULL, valor_atual_cents INTEGER NOT NULL, "
				+ "atualizado_em TEXT)");
		unitOfWork.update("CREATE INDEX IF NOT EXISTS idx_renda_transacao_data ON renda_transacao(data)");
		unitOfWork.update("CREATE INDEX IF NOT EXISTS idx_renda_transacao_conta ON renda_transacao(conta_id)");
		unitOfWork.update(
				"CREATE INDEX IF NOT EXISTS idx_renda_investimento_conta ON renda_investimento(conta_id)");
	}
}
