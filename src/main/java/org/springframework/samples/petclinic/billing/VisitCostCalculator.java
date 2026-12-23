package org.springframework.samples.petclinic.billing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;

/**
 * Calculates the cost of a single visit line and the total cost of a visit. The class has
 * no dependencies on the web or persistence layers.
 */
public final class VisitCostCalculator {

	private static final int SCALE = 2;

	private VisitCostCalculator() {
	}

	public static BigDecimal lineCost(BigDecimal unitPrice, Integer quantity) {
		if (unitPrice == null || unitPrice.signum() < 0) {
			throw new IllegalArgumentException("Unit price must not be negative");
		}
		if (quantity == null || quantity <= 0) {
			throw new IllegalArgumentException("Quantity must be positive");
		}
		return unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(SCALE, RoundingMode.HALF_UP);
	}

	public static BigDecimal total(Collection<? extends PricedLine> lines) {
		BigDecimal sum = BigDecimal.ZERO.setScale(SCALE);
		for (PricedLine line : lines) {
			sum = sum.add(lineCost(line.getUnitPrice(), line.getQuantity()));
		}
		return sum;
	}

}
