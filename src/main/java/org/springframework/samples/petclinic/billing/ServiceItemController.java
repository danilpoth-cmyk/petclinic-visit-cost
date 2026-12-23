package org.springframework.samples.petclinic.billing;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

/**
 * Service catalogue pages.
 */
@Controller
class ServiceItemController {

	private static final String FORM = "services/serviceForm";

	private final ServiceItemRepository services;

	ServiceItemController(ServiceItemRepository services) {
		this.services = services;
	}

	@InitBinder
	void setAllowedFields(WebDataBinder dataBinder) {
		dataBinder.setAllowedFields("name", "price");
	}

	@GetMapping("/services")
	String list(Model model) {
		model.addAttribute("services", this.services.findAllByOrderByNameAsc());
		return "services/serviceList";
	}

	@GetMapping("/services/new")
	String initCreationForm(Model model) {
		model.addAttribute("serviceItem", new ServiceItem());
		return FORM;
	}

	@PostMapping("/services/new")
	String processCreationForm(@Valid ServiceItem serviceItem, BindingResult result) {
		if (!result.hasFieldErrors("name") && this.services.existsByNameIgnoreCase(serviceItem.getName())) {
			result.rejectValue("name", "duplicate");
		}
		if (result.hasErrors()) {
			return FORM;
		}
		this.services.save(serviceItem);
		return "redirect:/services";
	}

	@GetMapping("/services/{serviceId}/edit")
	String initUpdateForm(@PathVariable("serviceId") int serviceId, Model model) {
		model.addAttribute("serviceItem", find(serviceId));
		return FORM;
	}

	@PostMapping("/services/{serviceId}/edit")
	String processUpdateForm(@PathVariable("serviceId") int serviceId, @Valid ServiceItem serviceItem,
			BindingResult result) {
		ServiceItem existing = find(serviceId);
		if (!result.hasFieldErrors("name")
				&& this.services.existsByNameIgnoreCaseAndIdNot(serviceItem.getName(), serviceId)) {
			result.rejectValue("name", "duplicate");
		}
		if (result.hasErrors()) {
			return FORM;
		}
		existing.setName(serviceItem.getName());
		existing.setPrice(serviceItem.getPrice());
		this.services.save(existing);
		return "redirect:/services";
	}

	private ServiceItem find(int serviceId) {
		return this.services.findById(serviceId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

}
