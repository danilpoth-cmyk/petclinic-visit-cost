package org.springframework.samples.petclinic.billing;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Data entered in the visit card: which service and how many.
 */
public class VisitLineForm {

	@NotNull(message = "{required}")
	private Integer serviceId;

	@NotNull(message = "{required}")
	@Min(value = 1, message = "{quantity.positive}")
	@Max(value = 1000, message = "{quantity.tooLarge}")
	private Integer quantity = 1;

	public Integer getServiceId() {
		return this.serviceId;
	}

	public void setServiceId(Integer serviceId) {
		this.serviceId = serviceId;
	}

	public Integer getQuantity() {
		return this.quantity;
	}

	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}

}
