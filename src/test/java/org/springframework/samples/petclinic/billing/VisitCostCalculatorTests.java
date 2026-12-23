package org.springframework.samples.petclinic.billing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

class VisitCostCalculatorTests {

	private static ServiceItem item(String price) {
		ServiceItem item = new ServiceItem();
		item.setName("Test");
		item.setPrice(new BigDecimal(price));
		return item;
	}

	@Test
	void calculatesLineCostAndTotal() {
		VisitLine first = new VisitLine(item("500.00"), 2);
		VisitLine second = new VisitLine(item("0.10"), 3);

		assertThat(first.getCost()).isEqualByComparingTo("1000.00");
		assertThat(VisitCostCalculator.total(List.of(first, second))).isEqualByComparingTo("1000.30");
	}

	@Test
	void totalOfEmptyVisitIsZero() {
		assertThat(VisitCostCalculator.total(List.of())).isEqualByComparingTo("0");
	}

	@Test
	void keepsPriceAfterCatalogueChange() {
		ServiceItem service = item("500.00");
		VisitLine line = new VisitLine(service, 1);

		service.setPrice(new BigDecimal("900.00"));

		assertThat(line.getUnitPrice()).isEqualByComparingTo("500.00");
	}

	@Test
	void rejectsNegativePrice() {
		assertThatIllegalArgumentException().isThrownBy(() -> new VisitLine(item("-1.00"), 1));
	}

	@Test
	void rejectsNonPositiveQuantity() {
		assertThatIllegalArgumentException().isThrownBy(() -> new VisitLine(item("1.00"), 0));
		assertThatIllegalArgumentException().isThrownBy(() -> new VisitLine(item("1.00"), -5));
	}

}
