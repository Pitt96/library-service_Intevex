package pe.intevex.library;

import org.junit.jupiter.api.Test;
import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class LibraryServiceApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	private String prestar(String memberId, String isbn) throws Exception {
		String body = mockMvc.perform(post("/loans").contentType(MediaType.APPLICATION_JSON)
				.content("{ \"memberId\": \"%s\", \"isbn\": \"%s\"}".formatted(memberId, isbn)))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(body, "$.id");
	}

	@Test
	void listaLosCuatroLibros() throws Exception {
		mockMvc.perform(get("/books"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(4));

	}
	@Test
	void libroInexistenteRespondeProblemDetail404() throws Exception {
		mockMvc.perform(get("/books/000"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.title").value("Recurso no encontrado"))
				.andExpect(jsonPath("$.instance").value("/books/000"));

	}

	@Test
	void creaUnLibro() throws Exception {
		mockMvc.perform(post("/books").contentType(MediaType.APPLICATION_JSON).content(
				"""
					{
						"isbn": "978-1491950357",
						"title": "Building Microservices",
						"author": "Sam Newman",
						"copies": 2
					}
				"""))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "/books/978-1491950357"))
				.andExpect(jsonPath("$.availableCopies").value(2));

	}

	@Test
	void rechazaUnLibroConDatosInvalidos() throws Exception {
		mockMvc.perform(post("/books").contentType(MediaType.APPLICATION_JSON).content(
			"""
				{
					"isbn": "978-1491950357",
					"title": "",
					"author":
					"Sam Newman",
					"copies": 0
				}
			"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.length()").value(2));

	}

	@Test
	void rechazaUnIsbnRepetido() throws Exception {
		mockMvc.perform(post("/books").contentType(MediaType.APPLICATION_JSON).content(
		"""
			{
				"isbn": "978-0132350884",
				"title": "Clean Code",
				"author": "Robert C. Martin",
				"copies": 1 
			}
		"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.title").value("Libro duplicado"));

	}

	@Test
	void prestaUnLibroYDescuentaUnaCopia() throws Exception {
		prestar("M-1", "978-0132350884");
		mockMvc.perform(get("/books/978-0132350884"))
				.andExpect(jsonPath("$.availableCopies").value(1));

	}

	@Test
	void noPrestaSiNoQuedanCopias() throws Exception {
		prestar("M-1", "978-1617294945");
		mockMvc.perform(post("/loans").contentType(MediaType.APPLICATION_JSON).content(
			"""
				{
					"memberId": "M-2",
					"isbn": "978-1617294945"
				}
			"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.title").value("Sin copias disponibles"))
				.andExpect(jsonPath("$.isbn").value("978-1617294945"));

	}

	@Test
	void rechazaUnPrestamoSinSocio() throws Exception {
		mockMvc.perform(post("/loans").contentType(MediaType.APPLICATION_JSON).content(
			"""
				{
					"isbn": "978-0134685991"
				}
			"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors[0].field").value("memberId"));

	}

	@Test
	void noEliminaUnLibroConCopiasPrestadas() throws Exception {
		prestar("M-1", "978-0132350884");
		mockMvc.perform(delete("/books/978-0132350884"))
				.andExpect(status().isConflict());

	}

	@Test
	void listaLosPrestamosDeUnSocio() throws Exception {
		prestar("M-3", "978-0134685991");
		mockMvc.perform(get("/members/M-3/loans"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1));
		mockMvc.perform(get("/members/M-99/loans"))
				.andExpect(status().isNotFound());

	}

	@Test
	void unEstudianteNoPuedeTenerMasDeTresPrestamos() throws Exception{
		prestar("M-1", "978-0132350884");
		prestar("M-1", "978-1617294945");
		prestar("M-1", "978-0134685991");

		mockMvc.perform(post("/loans").contentType(MediaType.APPLICATION_JSON).content(
			"""
				{
					"memberId": "M-1",
					"isbn": "978-0132350884"
				}
            """))
				.andDo(print())
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.maxLoans").value(3));
	}

	@Test
	void devuelveUnPrestamoYNoPermiteDevolverloOtraVez() throws Exception{
		String loanId = prestar("M-1", "978-0132350884");

		mockMvc.perform(post("/loans/{id}/return", loanId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("RETURNED"));

		mockMvc.perform(post("/loans/{id}/return", loanId))
				.andExpect(status().isConflict());
	}


}
