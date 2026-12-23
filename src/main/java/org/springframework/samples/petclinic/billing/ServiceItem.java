package org.springframework.samples.petclinic.billing;

import java.math.BigDecimal;

import org.springframework.samples.petclinic.model.BaseEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * An entry of the service catalogue.
 */
@Entity
@Table(name = "service_items")
public class ServiceItem extends BaseEntity {

	@NotBlank(message = "{required}")
	@Size(max = 80)
	private String name;

	@NotNull(message = "{required}")
	@DecimalMin(value = "0.00", message = "{price.negative}")
	@Digits(integer = 8, fraction = 2, message = "{price.format}")
	private BigDecimal price;

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public BigDecimal getPrice() {
		return this.price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

}
