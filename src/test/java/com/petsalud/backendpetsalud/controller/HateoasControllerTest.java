package com.petsalud.backendpetsalud.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class HateoasControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser
    void citaIncluyeEnlacesAMascotaYExpediente() throws Exception {
        mockMvc.perform(get("/api/citas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").value("http://localhost/api/citas/1"))
                .andExpect(jsonPath("$._links.mascota.href").value("http://localhost/api/mascotas/1"))
                .andExpect(jsonPath("$._links.expedientes.href").value("http://localhost/api/expedientes/mascota/1"));
    }

    @Test
    @WithMockUser
    void listadoDeCitasEsCollectionModel() throws Exception {
        mockMvc.perform(get("/api/citas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.citaList").isArray())
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    @WithMockUser
    void ventaEnlazaCadaProducto() throws Exception {
        mockMvc.perform(get("/api/ventas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.productos.length()").value(2))
                .andExpect(jsonPath("$._links['ventas-usuario'].href").exists());
    }

    @Test
    @WithMockUser
    void expedienteEnlazaMascotaYCitas() throws Exception {
        mockMvc.perform(get("/api/expedientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.expedienteMedicoList[0]._links.mascota").exists())
                .andExpect(jsonPath("$._embedded.expedienteMedicoList[0]._links['citas-mascota']").exists());
    }

    @Test
    @WithMockUser
    void agendarCitaRetorna201ConLocation() throws Exception {
        mockMvc.perform(post("/api/citas")
                        .param("mascotaId", "2")
                        .param("veterinarioId", "2")
                        .param("fechaHora", "2026-12-28T09:00:00")
                        .param("motivo", "Vacuna triple felina"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.estado").value("Agendada"));
    }

    @Test
    @WithMockUser
    void citaInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/api/citas/999")).andExpect(status().isNotFound());
    }

    @Test
    void sinAutenticacionRetorna401() throws Exception {
        mockMvc.perform(get("/api/citas")).andExpect(status().isUnauthorized());
    }

    @Test
    void documentacionOpenApiEsPublica() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("API Backend PETSALUD"));
    }

    @Test
    @WithMockUser
    void passwordNoSeExponeEnElJson() throws Exception {
        mockMvc.perform(get("/api/citas/1"))
                .andExpect(jsonPath("$.veterinario.password").doesNotExist());
    }
}
