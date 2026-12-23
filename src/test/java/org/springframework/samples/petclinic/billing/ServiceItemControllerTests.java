package org.springframework.samples.petclinic.billing;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ServiceItemController.class)
@DisabledInNativeImage
@DisabledInAotMode
class ServiceItemControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ServiceItemRepository services;

	@Test
	void rejectsNegativePrice() throws Exception {
		this.mockMvc.perform(post("/services/new").param("name", "X-ray").param("price", "-1"))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasFieldErrors("serviceItem", "price"));
		verify(this.services, never()).save(any());
	}

}
