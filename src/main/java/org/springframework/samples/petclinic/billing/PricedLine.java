package org.springframework.samples.petclinic.billing;

import java.math.BigDecimal;

/**
 * Anything that has a unit price and a quantity and can therefore be priced.
 */
public interface PricedLine {

	BigDecimal getUnitPrice();

	Integer getQuantity();

}
