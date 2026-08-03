package com.it.solution.stocks.products.domain;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.PreparedStatement;
import com.datastax.oss.driver.api.core.cql.ResultSet;
import com.datastax.oss.driver.api.core.cql.Row;

/**
 * Cassandra only allows {@code column = column + N} arithmetic on counter
 * columns, and {@code products.quantity} is a plain int (it needs to be
 * readable/settable like a normal field elsewhere). So stock adjustments use
 * a read-then-compare-and-set loop via a lightweight transaction instead:
 * read the current value, compute the new one, and apply it only if the
 * column still matches what was read.
 */
@Component
public class ProductStockManager {

	private static final int MAX_ATTEMPTS = 5;

	private final CqlSession session;
	private final PreparedStatement selectQuantityStatement;
	private final PreparedStatement casUpdateStatement;

	public ProductStockManager(CqlSession session) {
		this.session = session;
		this.selectQuantityStatement = session.prepare(
				"SELECT quantity FROM products WHERE id = ?");
		this.casUpdateStatement = session.prepare(
				"UPDATE products SET quantity = ? WHERE id = ? IF quantity = ?");
	}

	public boolean reserve(UUID productId, int quantity) {
		return adjust(productId, -quantity);
	}

	public void release(UUID productId, int quantity) {
		adjust(productId, quantity);
	}

	private boolean adjust(UUID productId, int delta) {
		for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
			Row row = session.execute(selectQuantityStatement.bind(productId)).one();
			if (row == null) {
				return false;
			}

			int current = row.getInt("quantity");
			int updated = current + delta;
			if (updated < 0) {
				return false;
			}

			ResultSet resultSet = session.execute(casUpdateStatement.bind(updated, productId, current));
			if (resultSet.wasApplied()) {
				return true;
			}
			// Another writer changed the row between the read and the CAS; retry.
		}
		return false;
	}
}
