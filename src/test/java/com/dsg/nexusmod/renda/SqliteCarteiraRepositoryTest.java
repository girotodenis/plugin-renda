package com.dsg.nexusmod.renda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.dsg.nexusmod.database.DatabaseSession;
import com.dsg.nexusmod.database.SessionFactory;
import com.dsg.nexusmod.renda.domain.Carteira;
import com.dsg.nexusmod.renda.infrastructure.SqliteCarteiraRepository;

class SqliteCarteiraRepositoryTest {

	@TempDir
	Path tempDir;

	@Test
	void persisteAtualizaEListaCarteirasViaUnitOfWork() {
		try (SessionFactory factory = new SessionFactory(tempDir)) {
			DatabaseSession session = (DatabaseSession) factory.openSession();
			SqliteCarteiraRepository repository = new SqliteCarteiraRepository(session);

			Carteira salva = repository.save(new Carteira(null, "Renda", "FII", "1000", "5%"));
			assertTrue(salva.getId() != null && salva.getId() > 0);
			assertEquals(1, repository.findAll().size());

			salva.setNome("Renda Atualizada");
			repository.save(salva);
			Optional<Carteira> found = repository.findById(salva.getId());
			assertTrue(found.isPresent());
			assertEquals("Renda Atualizada", found.get().getNome());

			repository.deleteById(salva.getId());
			assertTrue(repository.findAll().isEmpty());
		}
	}
}
